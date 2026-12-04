package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

/**
 * Solicitud de ingreso que el anfitrión debe aceptar o rechazar (H3).
 */
public class SolicitudAnfitrionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idSolicitud;
    private final String nombreJugador;

    public SolicitudAnfitrionDTO(Long idSolicitud, String nombreJugador) {
        this.idSolicitud = idSolicitud;
        this.nombreJugador = nombreJugador;
    }

    public Long getIdSolicitud() {
        return idSolicitud;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }
}
