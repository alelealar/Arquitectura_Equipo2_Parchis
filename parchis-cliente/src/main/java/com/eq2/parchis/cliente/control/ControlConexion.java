package com.eq2.parchis.cliente.control;

import com.eq2.parchis.cliente.modelo.EstadoConexion;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.SolicitudEntrante;
import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.dtos.ConfiguracionPartidaDTO;
import com.eq2.parchis.comunes.dtos.ConfiguracionPartidaDTO;
import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;
import com.eq2.parchis.comunes.dtos.RespuestaSolicitudDTO;
import com.eq2.parchis.comunes.dtos.SalaDTO;
import com.eq2.parchis.comunes.dtos.SolicitudAnfitrionDTO;
import com.eq2.parchis.comunes.dtos.SolicitudConexionDTO;
import com.eq2.parchis.comunes.eventos.ConectarEvento;
import com.eq2.parchis.comunes.eventos.ConfigurarPartidaEvento;
import com.eq2.parchis.comunes.eventos.IniciarPartidaEvento;
import com.eq2.parchis.comunes.eventos.ResponderSolicitudEvento;

import javax.swing.SwingUtilities;
import java.util.Objects;

/**
 * Controlador del CU Conectar partida: traduce las acciones de la sala
 * en eventos y las respuestas del servidor en cambios del modelo.
 */
public class ControlConexion implements IControlConexion {

    private final IModeloCliente modelo;
    private final IBusEventos bus;
    private volatile ConfiguracionPartidaDTO configuracionInicialPendiente;

    public ControlConexion(IModeloCliente modelo, IBusEventos bus) {
        this.modelo = Objects.requireNonNull(modelo);
        this.bus = Objects.requireNonNull(bus);
    }

    @Override
    public void solicitarConexion(String nombre, String host, int puerto) {
        modelo.setNombreJugador(nombre);
        modelo.setEstadoConexion(EstadoConexion.ESPERANDO_CONFIRMACION);
        ConectarEvento evento = new ConectarEvento(new SolicitudConexionDTO(nombre), host, puerto);
        // Abrir el socket puede tardar; no se bloquea la vista.
        Thread hilo = new Thread(() -> bus.publicar(evento), "control-conexion");
        hilo.setDaemon(true);
        hilo.start();
    }

    @Override
    public void crearPartida(String nombre, String host, int puerto, ConfiguracionPartidaDTO configuracion) {
        configuracionInicialPendiente = Objects.requireNonNull(configuracion);
        solicitarConexion(nombre, host, puerto);
    }

    @Override
    public void cancelarCreacion() {
        configuracionInicialPendiente = null;
    }

    @Override
    public void responderSolicitud(long idSolicitud, boolean aceptada) {
        modelo.quitarSolicitud(idSolicitud);
        bus.publicar(new ResponderSolicitudEvento(new RespuestaSolicitudDTO(idSolicitud, aceptada)));
    }

    // El servidor valida que quien lo pide sea el anfitrión.
    @Override
    public void iniciarPartida() {
        bus.publicar(new IniciarPartidaEvento());
    }

    @Override
    public void ingresoConfirmado(SalaDTO sala) {
        ejecutarEnEDT(() -> {
            modelo.actualizarSala(sala);
            ConfiguracionPartidaDTO configuracion = configuracionInicialPendiente;
            if (configuracion == null) {
                return;
            }
            configuracionInicialPendiente = null;
            if (!modelo.esAnfitrion()) {
                modelo.registrarConfiguracionRechazada("Esta sala ya tiene otro anfitrión.");
                return;
            }
            new Thread(() -> bus.publicar(new ConfigurarPartidaEvento(sala.getIdPartida(), configuracion)),
                    "configurar-partida-inicial").start();
        });
    }

    @Override
    public void solicitudRecibida(SolicitudAnfitrionDTO solicitud) {
        ejecutarEnEDT(() -> modelo.agregarSolicitud(
                new SolicitudEntrante(solicitud.getIdSolicitud(), solicitud.getNombreJugador())));
    }

    @Override
    public void jugadorUnido(JugadorDTO jugador) {
        ejecutarEnEDT(() -> modelo.agregarJugador(jugador));
    }

    @Override
    public void partidaConfigurada(Long idPartida, ConfiguracionPartidaDTO configuracion) {
        ejecutarEnEDT(() -> modelo.actualizarConfiguracion(idPartida, configuracion));
    }

    @Override
    public void configuracionRechazada(String motivo) {
        ejecutarEnEDT(() -> modelo.registrarConfiguracionRechazada(motivo));
    }

    @Override
    public void falloConexion(String mensaje) {
        ejecutarEnEDT(() -> modelo.registrarErrorConexion(mensaje));
    }

    @Override
    public void partidaIniciada(PartidaIniciadaDTO partida) {
        ejecutarEnEDT(() -> modelo.iniciarPartida(partida));
    }

    @Override
    public void inicioRechazado(String motivo) {
        ejecutarEnEDT(() -> modelo.registrarInicioRechazado(motivo));
    }

    // Las actualizaciones del modelo se hacen en el hilo de Swing.
    private void ejecutarEnEDT(Runnable accion) {
        if (SwingUtilities.isEventDispatchThread()) {
            accion.run();
        } else {
            SwingUtilities.invokeLater(accion);
        }
    }
}
