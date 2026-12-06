package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.ConfiguracionPartidaDTO;

import java.util.Objects;

/** Solicitud del anfitrión para guardar las reglas y el nombre de la sala. */
public class ConfigurarPartidaEvento extends EventoDeCliente {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final ConfiguracionPartidaDTO dto;

    public ConfigurarPartidaEvento(Long idPartida, ConfiguracionPartidaDTO dto) {
        this.idPartida = Objects.requireNonNull(idPartida);
        this.dto = Objects.requireNonNull(dto);
    }

    public Long getIdPartida() { return idPartida; }
    public ConfiguracionPartidaDTO getDto() { return dto; }
}
