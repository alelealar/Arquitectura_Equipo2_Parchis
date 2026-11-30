package Modelo;

import Dominio.Jugador;
import Dominio.SolicitudEntrante;
import ENUM.EstadoConexion;
import ENUM.MotivoRechazo;

import java.util.List;

/**
 * Contrato del modelo del cliente para el caso de uso "Conectarse a partida".
 * Guarda lo que el cliente sabe de la sala (jugadores, anfitrión, solicitudes
 * entrantes y estado de la conexión) y avisa a sus observadores cuando cambia.
 *
 * @author Equipo 2
 */
public interface IModeloCliente {

    /**
     * Registra una vista para que reciba las notificaciones del modelo.
     *
     * @param observador La vista que se va a suscribir.
     */
    void agregarObserver(IObserver observador);

    /**
     * Elimina una vista de la lista de suscriptores.
     *
     * @param observador La vista que se desea dar de baja.
     */
    void quitarObserver(IObserver observador);

    /**
     * @return el nombre de usuario que el jugador ya tiene definido.
     */
    String getNombreJugador();

    EstadoConexion getEstadoConexion();

    /**
     * Cambia el estado de la conexión y notifica a los observadores.
     */
    void setEstadoConexion(EstadoConexion estadoConexion);

    /**
     * @return los jugadores que el cliente conoce dentro de la sala de espera.
     */
    List<Jugador> getJugadores();

    /**
     * @return el jugador anfitrión de la partida, o null si aún no está en una sala.
     */
    Jugador getAnfitrion();

    /**
     * Guarda los datos de la sala enviados por el servidor, pasa al estado
     * {@link EstadoConexion#EN_SALA} y notifica a los observadores.
     */
    void actualizarSala(List<Jugador> jugadores, Jugador anfitrion);

    /**
     * Agrega un jugador nuevo a la sala y notifica a los observadores.
     */
    void agregarJugador(Jugador jugador);

    List<SolicitudEntrante> getSolicitudesEntrantes();

    /**
     * Registra una solicitud de un jugador que desea unirse (solo aplica al anfitrión).
     */
    void agregarSolicitud(SolicitudEntrante solicitud);

    /**
     * Retira una solicitud ya respondida por el anfitrión.
     */
    void quitarSolicitud(long idSolicitud);

    MotivoRechazo getMotivoRechazo();

    void setMotivoRechazo(MotivoRechazo motivoRechazo);

    String getMensajeError();

    void setMensajeError(String mensajeError);

    /**
     * @return true si el jugador de este cliente es el anfitrión de la partida.
     */
    boolean esAnfitrion();
}
