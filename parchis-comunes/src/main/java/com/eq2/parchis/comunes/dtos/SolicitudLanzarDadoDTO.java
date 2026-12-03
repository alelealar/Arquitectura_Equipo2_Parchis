package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

public class SolicitudLanzarDadoDTO implements Serializable {

    private static final long serialVersionUID = 1L;
    private final Long idPartida;

    public SolicitudLanzarDadoDTO(Long idPartida) {
        this.idPartida = idPartida;
    }

    public Long getIdPartida() {
        return idPartida;
    }
}
