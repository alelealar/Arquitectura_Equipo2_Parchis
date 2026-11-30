package Dominio;

/**
 * Representa, del lado del cliente anfitrión, la solicitud de un jugador
 * que desea unirse a la partida y que está pendiente de aceptar o rechazar.
 *
 * @author Equipo 2
 */
public class SolicitudEntrante {

    /**
     * Identificador de la solicitud (coincide con el de la conexión del solicitante).
     */
    private long idSolicitud;

    /**
     * Nombre del jugador que desea unirse.
     */
    private String nombreJugador;

    public SolicitudEntrante(long idSolicitud, String nombreJugador) {
        this.idSolicitud = idSolicitud;
        this.nombreJugador = nombreJugador;
    }

    public long getIdSolicitud() {
        return idSolicitud;
    }

    public void setIdSolicitud(long idSolicitud) {
        this.idSolicitud = idSolicitud;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public void setNombreJugador(String nombreJugador) {
        this.nombreJugador = nombreJugador;
    }
}
