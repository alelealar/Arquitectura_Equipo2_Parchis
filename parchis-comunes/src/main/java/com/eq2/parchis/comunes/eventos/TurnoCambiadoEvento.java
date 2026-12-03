package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.TurnoCambiadoDTO;

/**
 * Evento que notifica el cambio de turno
 * entre los jugadores de una partida.
 */
public class TurnoCambiadoEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final TurnoCambiadoDTO dto;

    public TurnoCambiadoEvento(TurnoCambiadoDTO dto) {
        this.dto = dto;
    }

    public TurnoCambiadoDTO getDto() {
        return dto;
    }
}