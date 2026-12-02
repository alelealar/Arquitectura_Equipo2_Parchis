package com.eq2.parchis.servidor.red;

import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.EventoDeCliente;
import com.eq2.parchis.comunes.eventos.EventoDeServidor;
import com.eq2.parchis.comunes.red.ConexionEventos;
import com.eq2.parchis.servidor.bus.BusEventosServidor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Prueba el ProxyServidor con clientes TCP reales que usan el mismo protocolo. */
class ProxyServidorTest {

    static class PingEvento extends EventoDeCliente { }
    static class PongEvento extends EventoDeServidor { }
    static class AvisoEvento extends EventoDeServidor { }

    private BusEventosServidor bus;
    private ProxyServidor proxy;
    private final BlockingQueue<Evento> recibidosEnBus = new LinkedBlockingQueue<>();

    @BeforeEach
    void iniciar() throws IOException {
        bus = new BusEventosServidor();
        bus.suscribir(Evento.class, recibidosEnBus::add);
        // Responde cada ping solo a quien lo envió
        bus.suscribir(PingEvento.class, e -> {
            PongEvento pong = new PongEvento();
            pong.setIdConexionDestino(e.getIdConexionOrigen());
            bus.publicar(pong);
        });
        proxy = new ProxyServidor(0, bus);
        proxy.iniciar();
    }

    @AfterEach
    void detener() {
        proxy.detener();
    }

    @Test
    void elPingRegresaSoloAQuienLoEnvio() throws Exception {
        try (ConexionEventos c1 = conectar(); ConexionEventos c2 = conectar()) {
            esperarConexiones(2);

            c1.enviar(new PingEvento());

            assertInstanceOf(PongEvento.class, c1.recibir());
            assertNull(recibirConEspera(c2), "c2 no debe recibir el pong de c1");
        }
    }

    @Test
    void elServidorMarcaElOrigenDelEvento() throws Exception {
        try (ConexionEventos c1 = conectar()) {
            esperarConexiones(1);
            PingEvento ping = new PingEvento();
            ping.setIdConexionOrigen(99L);

            c1.enviar(ping);

            Evento enBus = siguienteDelTipo(PingEvento.class);
            assertNotNull(enBus.getIdConexionOrigen());
            assertTrue(enBus.getIdConexionOrigen() != 99L, "el cliente no puede falsificar su origen");
        }
    }

    @Test
    void unEventoParaTodosLlegaATodos() throws Exception {
        try (ConexionEventos c1 = conectar(); ConexionEventos c2 = conectar()) {
            esperarConexiones(2);

            bus.publicar(new AvisoEvento());

            assertInstanceOf(AvisoEvento.class, c1.recibir());
            assertInstanceOf(AvisoEvento.class, c2.recibir());
        }
    }

    @Test
    void ignoraEventosDeServidorEnviadosPorUnCliente() throws Exception {
        try (ConexionEventos c1 = conectar(); ConexionEventos c2 = conectar()) {
            esperarConexiones(2);

            c1.enviar(new AvisoEvento());

            assertNull(recibirConEspera(c2), "un cliente no puede difundir eventos del servidor");
        }
    }

    @Test
    void avisaEnElBusCuandoUnClienteSeDesconecta() throws Exception {
        ConexionEventos c1 = conectar();
        esperarConexiones(1);

        c1.close();

        Evento evento = siguienteDelTipo(ConexionCerradaEvento.class);
        assertNotNull(evento.getIdConexionOrigen());
        esperarConexiones(0);
    }

    @Test
    void noPermiteIniciarDosVeces() {
        assertThrows(IllegalStateException.class, () -> proxy.iniciar());
    }

    private ConexionEventos conectar() throws IOException {
        return new ConexionEventos(new Socket("localhost", proxy.getPuerto()));
    }

    private void esperarConexiones(int esperadas) throws InterruptedException {
        long limite = System.currentTimeMillis() + 2000;
        while (proxy.getNumeroConexiones() != esperadas && System.currentTimeMillis() < limite) {
            Thread.sleep(10);
        }
        assertEquals(esperadas, proxy.getNumeroConexiones());
    }

    private Evento siguienteDelTipo(Class<? extends Evento> tipo) throws InterruptedException {
        long limite = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < limite) {
            Evento e = recibidosEnBus.poll(100, TimeUnit.MILLISECONDS);
            if (tipo.isInstance(e)) {
                return e;
            }
        }
        throw new AssertionError("No llegó al bus un " + tipo.getSimpleName());
    }

    /** Devuelve null si no llega nada en 300 ms; la lectura pendiente termina al cerrar la conexión. */
    private static Evento recibirConEspera(ConexionEventos conexion) throws Exception {
        CompletableFuture<Evento> lectura = CompletableFuture.supplyAsync(() -> {
            try {
                return conexion.recibir();
            } catch (IOException e) {
                return null;
            }
        });
        try {
            return lectura.get(300, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            return null;
        }
    }
}
