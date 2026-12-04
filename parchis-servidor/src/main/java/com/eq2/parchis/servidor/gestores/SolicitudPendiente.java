package com.eq2.parchis.servidor.gestores;

/**
 * Solicitud de ingreso que espera la respuesta del anfitrión (H3).
 */
public class SolicitudPendiente {

    private final long idSolicitud;
    private final long idConexion;
    private final String nombreJugador;

    public SolicitudPendiente(long idSolicitud, long idConexion, String nombreJugador) {
        this.idSolicitud = idSolicitud;
        this.idConexion = idConexion;
        this.nombreJugador = nombreJugador;
    }

    public long getIdSolicitud() {
        return idSolicitud;
    }

    public long getIdConexion() {
        return idConexion;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }
}
