package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

public class TurnoCambiadoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final Long idJugadorAnterior;
    private final Long idJugadorActual;

    public TurnoCambiadoDTO(Long idPartida, Long idJugadorAnterior, Long idJugadorActual) {
        this.idPartida = idPartida;
        this.idJugadorAnterior = idJugadorAnterior;
        this.idJugadorActual = idJugadorActual;
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public Long getIdJugadorAnterior() {
        return idJugadorAnterior;
    }

    public Long getIdJugadorActual() {
        return idJugadorActual;
    }
}