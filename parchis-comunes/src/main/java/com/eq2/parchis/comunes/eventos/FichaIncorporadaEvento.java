package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.FichaIncorporadaDTO;

/**
 * Notifica a los clientes que una ficha
 * fue incorporada correctamente al tablero.
 */
public class FichaIncorporadaEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final FichaIncorporadaDTO dto;

    public FichaIncorporadaEvento(FichaIncorporadaDTO dto) {
        this.dto = dto;
    }

    public FichaIncorporadaDTO getDto() {
        return dto;
    }
}