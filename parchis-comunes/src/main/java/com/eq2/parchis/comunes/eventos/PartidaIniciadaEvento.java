package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;

import java.util.Objects;

/**
 * Avisa a un jugador de la sala que la partida comenzó (H3).
 */
public class PartidaIniciadaEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final PartidaIniciadaDTO dto;

    public PartidaIniciadaEvento(PartidaIniciadaDTO dto, Long idConexionDestino) {
        this.dto = dto;
        setIdConexionDestino(Objects.requireNonNull(idConexionDestino));
    }

    public PartidaIniciadaDTO getDto() {
        return dto;
    }
}
