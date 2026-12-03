package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

public class PenalizacionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final Long idJugador;
    private final FichaDTO fichaPenalizada;
    private final String motivo;

    public PenalizacionDTO(Long idPartida, Long idJugador, FichaDTO fichaPenalizada, String motivo) {
        this.idPartida = idPartida;
        this.idJugador = idJugador;
        this.fichaPenalizada = fichaPenalizada;
        this.motivo = motivo;
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public Long getIdJugador() {
        return idJugador;
    }

    public FichaDTO getFichaPenalizada() {
        return fichaPenalizada;
    }

    public String getMotivo() {
        return motivo;
    }
}