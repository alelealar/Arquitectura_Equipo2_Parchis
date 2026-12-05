package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

/**
 * Transporta la solicitud de incorporación
 * de una ficha al tablero.
 */
public class SolicitudIncorporarFichaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final Long idFicha;

    public SolicitudIncorporarFichaDTO(Long idPartida, Long idFicha) {
        this.idPartida = idPartida;
        this.idFicha = idFicha;
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public Long getIdFicha() {
        return idFicha;
    }
}