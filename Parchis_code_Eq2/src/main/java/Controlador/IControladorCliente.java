package Controlador;

import Dominio.Jugador;
import ENUM.MotivoRechazo;

import java.util.List;

/**
 * Contrato del controlador del cliente para el caso de uso "Conectarse a partida".
 *
 * Incluye las acciones que la vista le pide al controlador (solicitar conexión y
 * responder solicitudes) y los avisos que el servidor le envía al cliente
 * (conexión fallida, solicitud recibida, ingreso confirmado, solicitud rechazada
 * y jugador unido).
 *
 * @author Equipo 2
 */
public interface IControladorCliente {

    // ---------------------- Acciones que dispara la vista ----------------------

    /**
     * Intenta conectarse al servidor y enviarle la solicitud de conexión con el
     * nombre del jugador (pasos 4 al 6 del flujo principal).
     *
     * @param host   Dirección del servidor.
     * @param puerto Puerto del servidor.
     */
    void solicitarConexion(String host, int puerto);

    /**
     * El anfitrión acepta o rechaza la solicitud de un jugador.
     *
     * @param idSolicitud Solicitud que se responde.
     * @param aceptada    true si presionó "Aceptar", false si presionó "Rechazar".
     */
    void responderSolicitud(long idSolicitud, boolean aceptada);

    // ------------------------ Avisos que envía el servidor ------------------------

    /**
     * No fue posible conectarse con el servidor.
     */
    void conexionFallida(String mensaje);

    /**
     * Llegó la solicitud de un jugador que desea unirse (solo la recibe el anfitrión).
     */
    void solicitudRecibida(long idSolicitud, String nombreJugador);

    /**
     * El servidor admitió al jugador y envía los datos de la sala.
     */
    void ingresoConfirmado(List<Jugador> jugadores, Jugador anfitrion);

    /**
     * El servidor rechazó la solicitud de conexión.
     */
    void solicitudRechazada(MotivoRechazo motivo);

    /**
     * Otro jugador se unió a la sala.
     */
    void jugadorUnido(Jugador jugador);
}
