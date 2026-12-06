package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.ConfiguracionPartidaDTO;

import java.util.Objects;

/** Anuncia a la sala la configuración que guardó el anfitrión. */
public class PartidaConfiguradaEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final ConfiguracionPartidaDTO dto;

    public PartidaConfiguradaEvento(Long idPartida, ConfiguracionPartidaDTO dto, Long idConexionDestino) {
        this.idPartida = Objects.requireNonNull(idPartida);
        this.dto = Objects.requireNonNull(dto);
        setIdConexionDestino(Objects.requireNonNull(idConexionDestino));
    }

    public Long getIdPartida() { return idPartida; }
    public ConfiguracionPartidaDTO getDto() { return dto; }
}
