package Servidor;

import Dominio.Jugador;
import ENUM.MotivoRechazo;
import ENUM.TipoResultado;

/**
 * Resultado que devuelve la sala del servidor al procesar una solicitud de
 * conexión: admitido (con el jugador ya registrado), pendiente de aprobación
 * del anfitrión o rechazado (con su motivo).
 *
 * @author Equipo 2
 */
public class ResultadoConexion {

    /** Tipo de resultado obtenido. */
    private TipoResultado tipo;

    /** Conexión del jugador que hizo la solicitud. */
    private long idConexionSolicitante;

    /** Jugador registrado (solo cuando el resultado es ADMITIDO). */
    private Jugador jugador;

    /** Motivo del rechazo (solo cuando el resultado es RECHAZADO). */
    private MotivoRechazo motivo;

    private ResultadoConexion(TipoResultado tipo, long idConexionSolicitante, Jugador jugador, MotivoRechazo motivo) {
        this.tipo = tipo;
        this.idConexionSolicitante = idConexionSolicitante;
        this.jugador = jugador;
        this.motivo = motivo;
    }

    public static ResultadoConexion admitido(long idConexionSolicitante, Jugador jugador) {
        return new ResultadoConexion(TipoResultado.ADMITIDO, idConexionSolicitante, jugador, null);
    }

    public static ResultadoConexion pendiente(long idConexionSolicitante) {
        return new ResultadoConexion(TipoResultado.PENDIENTE, idConexionSolicitante, null, null);
    }

    public static ResultadoConexion rechazado(long idConexionSolicitante, MotivoRechazo motivo) {
        return new ResultadoConexion(TipoResultado.RECHAZADO, idConexionSolicitante, null, motivo);
    }

    public TipoResultado getTipo() {
        return tipo;
    }

    public long getIdConexionSolicitante() {
        return idConexionSolicitante;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public MotivoRechazo getMotivo() {
        return motivo;
    }
}
