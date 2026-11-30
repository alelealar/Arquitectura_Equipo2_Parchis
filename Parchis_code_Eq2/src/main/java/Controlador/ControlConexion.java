package Controlador;

import Dominio.Jugador;
import Dominio.SolicitudEntrante;
import ENUM.EstadoConexion;
import ENUM.MotivoRechazo;
import Modelo.IModeloCliente;
import Simulacion.ServidorSimulado;

import java.io.IOException;
import java.util.List;

/**
 * Controlador del cliente para el caso de uso "Conectarse a partida".
 * Recibe las acciones de la vista y los avisos del servidor y los traduce en
 * cambios sobre el {@link IModeloCliente}. No contiene reglas de negocio.
 *
 * NOTA: por ahora la comunicación con el servidor está simulada
 * ({@link ServidorSimulado}); cuando se implemente el manejo de sockets, esa
 * dependencia se sustituirá por la conexión real.
 *
 * @author Equipo 2
 */
public class ControlConexion implements IControladorCliente {

    private final IModeloCliente modelo;

    private final ServidorSimulado servidor;

    /** Identificador de la conexión abierta con el servidor (0 si no hay conexión). */
    private long idConexion;

    public ControlConexion(IModeloCliente modelo, ServidorSimulado servidor) {
        this.modelo = modelo;
        this.servidor = servidor;
    }

    @Override
    public void solicitarConexion(String host, int puerto) {
        // Paso 4: se establece la conexión con el servidor
        try {
            idConexion = servidor.conectar(host, puerto, this);
        } catch (IOException e) {
            conexionFallida("No se pudo conectar al servidor");
            return;
        }
        // Paso 6: se muestra "Esperar confirmación"
        modelo.setEstadoConexion(EstadoConexion.ESPERANDO_CONFIRMACION);
        // Paso 5: se envía la solicitud de conexión con el nombre del jugador
        servidor.enviarSolicitudConexion(idConexion, modelo.getNombreJugador());
    }

    @Override
    public void responderSolicitud(long idSolicitud, boolean aceptada) {
        modelo.quitarSolicitud(idSolicitud);
        servidor.enviarRespuestaSolicitud(idConexion, idSolicitud, aceptada);
    }

    @Override
    public void conexionFallida(String mensaje) {
        modelo.setMensajeError(mensaje);
        modelo.setEstadoConexion(EstadoConexion.ERROR_CONEXION);
    }

    @Override
    public void solicitudRecibida(long idSolicitud, String nombreJugador) {
        modelo.agregarSolicitud(new SolicitudEntrante(idSolicitud, nombreJugador));
    }

    @Override
    public void ingresoConfirmado(List<Jugador> jugadores, Jugador anfitrion) {
        modelo.actualizarSala(jugadores, anfitrion);
    }

    @Override
    public void solicitudRechazada(MotivoRechazo motivo) {
        modelo.setMotivoRechazo(motivo);
        modelo.setEstadoConexion(EstadoConexion.SOLICITUD_RECHAZADA);
    }

    @Override
    public void jugadorUnido(Jugador jugador) {
        modelo.agregarJugador(jugador);
    }
}
