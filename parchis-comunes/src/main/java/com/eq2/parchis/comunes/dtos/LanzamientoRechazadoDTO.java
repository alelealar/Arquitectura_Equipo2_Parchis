package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

public class LanzamientoRechazadoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final String motivo;

    public LanzamientoRechazadoDTO(Long idPartida, String motivo) {
        this.idPartida = idPartida;
        this.motivo = motivo;
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public String getMotivo() {
        return motivo;
    }
}