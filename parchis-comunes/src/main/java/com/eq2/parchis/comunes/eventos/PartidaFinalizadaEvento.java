package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.PartidaFinalizadaDTO;

/**
 * Notifica a los clientes que la partida termino
 */
public class PartidaFinalizadaEvento extends EventoDeServidor {
    private static final long serialVersionUID = 1L;

    private final PartidaFinalizadaDTO dto;

    public PartidaFinalizadaEvento(PartidaFinalizadaDTO dto) {
        this.dto = dto;
    }

    public PartidaFinalizadaDTO getDto() {
        return dto;
    }
}