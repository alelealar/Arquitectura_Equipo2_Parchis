package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;

/**
 * Evento que notifica el resultado del lanzamiento
 * del dado a los jugadores de la partida.
 */
public class DadoLanzadoEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final DadoLanzadoDTO dto;

    public DadoLanzadoEvento(DadoLanzadoDTO dto) {
        this.dto = dto;
    }

    public DadoLanzadoDTO getDto() {
        return dto;
    }
}