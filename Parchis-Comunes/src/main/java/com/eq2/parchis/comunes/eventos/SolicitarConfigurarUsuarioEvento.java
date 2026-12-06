package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.SolicitudConfigurarUsuarioDTO;

/**
 * Evento enviado por el cliente para solicitar
 * un cambio de color y avatar.
 *
 */
public class SolicitarConfigurarUsuarioEvento extends EventoDeCliente {

    private static final long serialVersionUID = 1L;

    private final SolicitudConfigurarUsuarioDTO dto;

    public SolicitarConfigurarUsuarioEvento(SolicitudConfigurarUsuarioDTO dto) {
        this.dto = dto;
    }

    public SolicitudConfigurarUsuarioDTO getDto() {
        return dto;
    }
}