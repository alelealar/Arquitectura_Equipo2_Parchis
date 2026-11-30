import com.parchis.cliente.bus.BusEventosCliente;
import com.parchis.cliente.control.*;
import com.parchis.cliente.modelo.*;
import com.parchis.cliente.red.ConexionCliente;
import com.parchis.cliente.vista.*;
import com.parchis.comunes.dto.ConfiguracionDTO;
import com.parchis.cliente.vista.SelectorNumero;
import com.parchis.comunes.eventos.*;
import com.parchis.comunes.red.CodecEventos;
import com.parchis.servidor.dominio.*;
import com.parchis.servidor.red.ServidorTCP;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import javax.swing.*;
import java.awt.Component;
import java.awt.Container;

/** Pruebas de contrato y recorrido TCP real, sin bibliotecas externas. */
public final class ConfigurarPartidaTest {
    private static int comprobaciones;
    private static void verificar(boolean valor, String mensaje) {
        comprobaciones++;
        if (!valor) throw new AssertionError(mensaje);
    }
    private static void edt(Runnable r) throws Exception { SwingUtilities.invokeAndWait(r); }
    private static void esperar(java.util.function.BooleanSupplier condicion, String mensaje) throws Exception {
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < limite) {
            AtomicBoolean listo = new AtomicBoolean();
            edt(() -> listo.set(condicion.getAsBoolean()));
            if (listo.get()) { verificar(true, mensaje); return; }
            Thread.sleep(10);
        }
        throw new AssertionError("Tiempo agotado: " + mensaje);
    }
    private static final class Remoto implements AutoCloseable {
        private final Socket socket;
        private final BufferedReader entrada;
        private final BufferedWriter salida;
        Remoto(int puerto) throws IOException {
            socket = new Socket("127.0.0.1", puerto); socket.setSoTimeout(3000);
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            salida = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        }
        EventoBase pedir(EventoBase evento) throws IOException { return trama(CodecEventos.serializar(evento)); }
        EventoBase trama(String trama) throws IOException {
            salida.write(trama); salida.newLine(); salida.flush();
            return CodecEventos.deserializar(entrada.readLine());
        }
        public void close() throws IOException { socket.close(); }
    }
    public static void main(String[] args) throws Exception {
        ConfiguracionDTO config = new ConfiguracionDTO("Sala Ñ | amigos\n🎲", 4, 3, 5);
        EventoBase[] eventos = {
            new ConfigurarPartidaEvent(config), new PartidaConfiguradaEvent("id", "127.0.0.1:5000", config),
            new EliminarPartidaEvent("id"), new PartidaEliminadaEvent("id"), new ErrorConfiguracionEvent("Error ñ\n|")
        };
        for (EventoBase evento : eventos) {
            EventoBase copia = CodecEventos.deserializar(CodecEventos.serializar(evento));
            verificar(copia.getClass() == evento.getClass(), "Tipo conservado");
            verificar(copia.getIdEvento().equals(evento.getIdEvento()), "Identidad conservada");
            verificar(copia.getTimestamp() == evento.getTimestamp(), "Fecha conservada");
            verificar(CodecEventos.serializar(copia).equals(CodecEventos.serializar(evento)), "Payload conservado");
        }
        try { CodecEventos.deserializar("P1|mal"); throw new AssertionError("Trama aceptada"); }
        catch (IllegalArgumentException esperado) { verificar(true, "Trama rechazada"); }

        Partida partida = new Partida(); partida.crear(config);
        verificar(partida.getEstadoPartida() == EstadoPartida.EN_ESPERA, "Estado inicial");
        verificar(partida.getTablero().getCantidadFichasPorJugador() == 4, "Tablero inicial");
        partida.descartar(); verificar(partida.getEstadoPartida() == EstadoPartida.DESCARTADA, "Estado descartado");
        try { partida.descartar(); throw new AssertionError("Segundo descarte permitido"); }
        catch (IllegalStateException esperado) { verificar(true, "Precondición de descarte"); }

        try (BusEventosCliente bus = new BusEventosCliente()) {
            AtomicInteger solicitudes = new AtomicInteger();
            CountDownLatch barrera = new CountDownLatch(1);
            bus.suscribir(e -> { if (e instanceof ConfigurarPartidaEvent) solicitudes.incrementAndGet(); else barrera.countDown(); });
            ModeloCliente local = new ModeloCliente();
            ControlConfiguracion control = new ControlConfiguracion(local, bus);
            edt(() -> control.procesarConfiguracion(" ", 4, 3, 5));
            verificar(local.isError(), "Validación del cliente");
            bus.publicar(new ErrorConfiguracionEvent("barrera"));
            verificar(barrera.await(2, TimeUnit.SECONDS), "Bus asíncrono atendido");
            verificar(solicitudes.get() == 0, "No publicar datos inválidos");
        }

        try (ServidorTCP servidor = new ServidorTCP("127.0.0.1", 0)) {
            AtomicReference<Throwable> falloServidor = new AtomicReference<>();
            Thread hilo = new Thread(() -> { try { servidor.atender(); } catch (Throwable e) { falloServidor.set(e); } });
            hilo.setDaemon(true); hilo.start();
            try (Remoto remoto = new Remoto(servidor.getPuerto()); Remoto otro = new Remoto(servidor.getPuerto())) {
                ConfiguracionDTO[] invalidas = {
                    new ConfiguracionDTO(" ",4,3,5), new ConfiguracionDTO("a".repeat(61),4,3,5),
                    new ConfiguracionDTO("Sala",2,3,5), new ConfiguracionDTO("Sala",7,3,5),
                    new ConfiguracionDTO("Sala",4,0,5), new ConfiguracionDTO("Sala",4,6,5),
                    new ConfiguracionDTO("Sala",4,3,0), new ConfiguracionDTO("Sala",4,3,7)
                };
                for (ConfiguracionDTO c : invalidas) {
                    verificar(remoto.pedir(new ConfigurarPartidaEvent(c)) instanceof ErrorConfiguracionEvent, "Servidor rechaza rango inválido");
                    verificar(servidor.getJuego().getCantidadPartidas() == 0, "No registra partida inválida");
                }
                verificar(remoto.trama("mensaje inválido") instanceof ErrorConfiguracionEvent, "Error de protocolo vuelve al cliente");
                verificar(remoto.pedir(new PartidaEliminadaEvent("falso")) instanceof ErrorConfiguracionEvent, "Rechazar respuesta falsificada");
                PartidaConfiguradaEvent creada = (PartidaConfiguradaEvent)remoto.pedir(new ConfigurarPartidaEvent(config));
                verificar(mismaConfiguracion(creada.getConfiguracion(), config), "Configuración viaja por TCP");
                verificar(servidor.getJuego().getCantidadPartidas() == 1, "Registro de sala");
                verificar(remoto.pedir(new ConfigurarPartidaEvent(config)) instanceof ErrorConfiguracionEvent, "Evitar sala duplicada por conexión");
                verificar(otro.pedir(new EliminarPartidaEvent(creada.getIdPartida())) instanceof ErrorConfiguracionEvent, "Otro cliente no borra la sala");
                verificar(servidor.getJuego().getCantidadPartidas() == 1, "Sala ajena conservada");
                Partida entidad = servidor.getJuego().getPartidaDisponible(creada.getIdPartida());
                verificar(remoto.pedir(new EliminarPartidaEvent(creada.getIdPartida())) instanceof PartidaEliminadaEvent, "Eliminar por TCP");
                verificar(entidad.getEstadoPartida() == EstadoPartida.DESCARTADA, "Entidad descartada");
                verificar(servidor.getJuego().getCantidadPartidas() == 0, "Baja del registro");
                for (ConfiguracionDTO limite : new ConfiguracionDTO[]{new ConfiguracionDTO("Mínimo",3,1,1),new ConfiguracionDTO("Máximo",6,5,6)}) {
                    PartidaConfiguradaEvent nueva = (PartidaConfiguradaEvent)remoto.pedir(new ConfigurarPartidaEvent(limite));
                    verificar(mismaConfiguracion(nueva.getConfiguracion(), limite), "Límites válidos");
                    remoto.pedir(new EliminarPartidaEvent(nueva.getIdPartida()));
                }
                remoto.pedir(new ConfigurarPartidaEvent(config));
            }
            esperar(() -> servidor.getJuego().getCantidadPartidas() == 0, "Limpiar sala al desconectar");

            ModeloCliente modelo = new ModeloCliente();
            AtomicBoolean notificacionFueraEDT = new AtomicBoolean();
            modelo.agregarObservador(() -> { if (!SwingUtilities.isEventDispatchThread()) notificacionFueraEDT.set(true); });
            try (ConexionCliente conexion = new ConexionCliente("127.0.0.1", servidor.getPuerto(), modelo)) {
                ControlConfiguracion control = new ControlConfiguracion(modelo, conexion.getBus());
                AtomicReference<VistaConfiguracion> formulario = new AtomicReference<>();
                edt(() -> {
                    formulario.set(new VistaConfiguracion(control, modelo));
                    new VistaTablero(control, modelo);
                    formulario.get().confirmarConfiguracion("Sala desde UI", 6, 5, 6);
                });
                esperar(() -> modelo.getIdPartida() != null, "Cliente recibe sala");
                edt(() -> {
                    verificar(modelo.getMensaje().equals("La partida ha sido configurada con éxito"), "Mensaje de éxito");
                    verificar(!modelo.isMostrarTablero(), "Esperar OK");
                    formulario.get().presionarOK(); verificar(modelo.isMostrarTablero(), "OK abre tablero");
                    control.eliminarPartidaConfigurada(modelo.getIdPartida());
                });
                esperar(() -> modelo.getIdPartida() == null && !modelo.isPendiente(), "Borrado actualiza modelo");
                edt(() -> {
                    verificar(modelo.getConfig() == null && modelo.getInfoConexion() == null && !modelo.isMostrarTablero(), "Caché limpia");
                    verificar(formulario.get().getNombreSala().isEmpty(), "Formulario restaura nombre vacío");
                    verificar(formulario.get().getCantidadFichas() == 4
                            && formulario.get().getCasillasSeguras() == 3
                            && formulario.get().getNumDadoSalida() == 5, "Formulario restaura 4,3,5");
                    formulario.get().confirmarConfiguracion("Segunda sala", 3, 1, 1);
                });
                esperar(() -> modelo.getIdPartida() != null, "Crear nuevamente desde el mismo cliente");
                verificar(!notificacionFueraEDT.get(), "Observer ejecuta en EDT");
            }
            esperar(() -> servidor.getJuego().getCantidadPartidas() == 0, "Cerrar cliente limpia sala");
            verificar(falloServidor.get() == null, "Servidor sigue atendiendo");
        }
        System.out.println("OK: " + comprobaciones + " comprobaciones; TCP, validación, dominio, MVC y restauración del formulario.");
    }
    private static boolean mismaConfiguracion(ConfiguracionDTO primera, ConfiguracionDTO segunda) {
        return primera.getNombreSala().equals(segunda.getNombreSala())
                && primera.getCantidadFichas() == segunda.getCantidadFichas()
                && primera.getCasillasSeguras() == segunda.getCasillasSeguras()
                && primera.getNumDadoSalida() == segunda.getNumDadoSalida();
    }
}
