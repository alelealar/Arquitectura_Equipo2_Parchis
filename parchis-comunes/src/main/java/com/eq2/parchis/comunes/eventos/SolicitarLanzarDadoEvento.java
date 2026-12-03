package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.SolicitudLanzarDadoDTO;

/**
 * Evento mediante el cual el cliente solicita
 * realizar un lanzamiento de dado.
 */
public class SolicitarLanzarDadoEvento extends EventoDeCliente {

    private static final long serialVersionUID = 1L;

    private final SolicitudLanzarDadoDTO dto;

    public SolicitarLanzarDadoEvento(SolicitudLanzarDadoDTO dto) {
        this.dto = dto;
    }

    public SolicitudLanzarDadoDTO getDto() {
        return dto;
    }
}