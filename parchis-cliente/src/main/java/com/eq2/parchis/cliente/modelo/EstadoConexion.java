package com.eq2.parchis.cliente.modelo;

/**
 * Estado del cliente respecto a la sala (H3).
 */
public enum EstadoConexion {
    DESCONECTADO,
    ESPERANDO_CONFIRMACION,
    EN_SALA,
    ERROR_CONEXION,
    SOLICITUD_RECHAZADA,
    // H3: la partida de la sala ya comenzó.
    EN_PARTIDA
}
