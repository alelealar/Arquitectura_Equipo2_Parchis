package ENUM;

/**
 * Define los estados por los que pasa un cliente mientras intenta conectarse
 * a una partida. La vista utiliza este estado para decidir qué pantalla mostrar
 * (Esperar confirmación, Error al unirse, Solicitud rechazada o Sala de espera).
 *
 * @author Equipo 2
 */
public enum EstadoConexion {

    /**
     * El cliente todavía no se ha conectado a ningún servidor.
     */
    DESCONECTADO,

    /**
     * La solicitud de conexión fue enviada y se espera la respuesta del servidor/anfitrión.
     */
    ESPERANDO_CONFIRMACION,

    /**
     * El jugador fue admitido y se encuentra en la sala de espera de la partida.
     */
    EN_SALA,

    /**
     * No fue posible establecer la conexión con el servidor (servidor inalcanzable o dirección inválida).
     */
    ERROR_CONEXION,

    /**
     * El servidor o el anfitrión rechazaron la solicitud de conexión.
     */
    SOLICITUD_RECHAZADA
}
