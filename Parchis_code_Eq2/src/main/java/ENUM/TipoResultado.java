package ENUM;

/**
 * Define los posibles resultados que el servidor devuelve al procesar
 * una solicitud de conexión a la partida.
 *
 * @author Equipo 2
 */
public enum TipoResultado {

    /**
     * El jugador fue registrado en la partida.
     */
    ADMITIDO,

    /**
     * La solicitud es válida y queda a la espera de que el anfitrión la acepte.
     */
    PENDIENTE,

    /**
     * La solicitud fue rechazada (ver {@link MotivoRechazo}).
     */
    RECHAZADO
}
