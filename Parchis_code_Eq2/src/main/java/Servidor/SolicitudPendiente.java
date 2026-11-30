package Servidor;

/**
 * Solicitud de conexión válida que el servidor tiene registrada mientras
 * espera la respuesta del anfitrión.
 *
 * @author Equipo 2
 */
public class SolicitudPendiente {

    /** Identificador de la conexión del jugador que solicitó unirse. */
    private long idConexion;

    /** Nombre con el que el jugador desea entrar a la partida. */
    private String nombreJugador;

    public SolicitudPendiente(long idConexion, String nombreJugador) {
        this.idConexion = idConexion;
        this.nombreJugador = nombreJugador;
    }

    public long getIdConexion() {
        return idConexion;
    }

    public void setIdConexion(long idConexion) {
        this.idConexion = idConexion;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public void setNombreJugador(String nombreJugador) {
        this.nombreJugador = nombreJugador;
    }
}
