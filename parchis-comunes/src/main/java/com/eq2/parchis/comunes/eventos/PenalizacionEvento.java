package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.PenalizacionDTO;

/**
 * Evento que notifica la penalización de un jugador
 * por obtener tres seises consecutivos.
 */
public class PenalizacionEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final PenalizacionDTO dto;

    public PenalizacionEvento(PenalizacionDTO dto) {
        this.dto = dto;
    }

    public PenalizacionDTO getDto() {
        return dto;
    }
}