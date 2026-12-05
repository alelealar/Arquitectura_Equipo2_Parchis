package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;
import java.util.List;

public class PartidaFinalizadaDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final Long idGanador;
    private final String nombreGanador;
    private final List<EntradaRankingDTO> ranking;

    public PartidaFinalizadaDTO(Long idPartida, Long idGanador, String nombreGanador,
                                List<EntradaRankingDTO> ranking) {
        this.idPartida = idPartida;
        this.idGanador = idGanador;
        this.nombreGanador = nombreGanador;
        this.ranking = ranking != null ? List.copyOf(ranking) : List.of();
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public Long getIdGanador() {
        return idGanador;
    }

    public String getNombreGanador() {
        return nombreGanador;
    }

    public List<EntradaRankingDTO> getRanking() {
        return ranking;
    }
}