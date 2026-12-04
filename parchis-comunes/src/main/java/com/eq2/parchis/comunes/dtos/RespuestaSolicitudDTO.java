package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

/**
 * Respuesta del anfitrión a una solicitud de ingreso (H3).
 */
public class RespuestaSolicitudDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idSolicitud;
    private final boolean aceptada;

    public RespuestaSolicitudDTO(Long idSolicitud, boolean aceptada) {
        this.idSolicitud = idSolicitud;
        this.aceptada = aceptada;
    }

    public Long getIdSolicitud() {
        return idSolicitud;
    }

    public boolean isAceptada() {
        return aceptada;
    }
}
