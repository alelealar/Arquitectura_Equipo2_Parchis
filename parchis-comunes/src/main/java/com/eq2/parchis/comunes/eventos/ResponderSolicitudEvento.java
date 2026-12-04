package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.RespuestaSolicitudDTO;

/**
 * Respuesta del anfitrión a una solicitud de ingreso (H3).
 */
public class ResponderSolicitudEvento extends EventoDeCliente {

    private static final long serialVersionUID = 1L;

    private final RespuestaSolicitudDTO dto;

    public ResponderSolicitudEvento(RespuestaSolicitudDTO dto) {
        this.dto = dto;
    }

    public RespuestaSolicitudDTO getDto() {
        return dto;
    }
}
