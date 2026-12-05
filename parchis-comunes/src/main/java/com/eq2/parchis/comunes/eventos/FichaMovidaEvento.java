package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;

/**
 * Avisa a todos los jugadores que una ficha se movió.
 */
public class FichaMovidaEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final FichaMovidaDTO dto;

    public FichaMovidaEvento(FichaMovidaDTO dto) {
        this.dto = dto;
    }

    public FichaMovidaDTO getDto() {
        return dto;
    }
}
