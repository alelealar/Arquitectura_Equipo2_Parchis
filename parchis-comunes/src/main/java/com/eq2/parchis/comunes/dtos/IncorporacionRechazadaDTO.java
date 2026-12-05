package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

/**
 * Transporta el motivo por el cual se rechazó
 * una solicitud de incorporación de ficha.
 */
public class IncorporacionRechazadaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final Long idFicha;
    private final String motivo;

    public IncorporacionRechazadaDTO(Long idPartida, Long idFicha, String motivo) {
        this.idPartida = idPartida;
        this.idFicha = idFicha;
        this.motivo = motivo;
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public Long getIdFicha() {
        return idFicha;
    }

    public String getMotivo() {
        return motivo;
    }
}