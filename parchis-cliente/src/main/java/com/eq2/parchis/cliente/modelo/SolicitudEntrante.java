package com.eq2.parchis.cliente.modelo;

/**
 * Solicitud de ingreso que ve el anfitrión en su sala (H3).
 */
public class SolicitudEntrante {

    private final long idSolicitud;
    private final String nombreJugador;

    public SolicitudEntrante(long idSolicitud, String nombreJugador) {
        this.idSolicitud = idSolicitud;
        this.nombreJugador = nombreJugador;
    }

    public long getIdSolicitud() {
        return idSolicitud;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    @Override
    public String toString() {
        return nombreJugador;
    }
}
