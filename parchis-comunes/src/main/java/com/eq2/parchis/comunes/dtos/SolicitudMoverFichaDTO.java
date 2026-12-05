package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

/**
 * Ficha que el jugador en turno quiere mover con su movimiento pendiente.
 */
public class SolicitudMoverFichaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final Long idFicha;

    public SolicitudMoverFichaDTO(Long idPartida, Long idFicha) {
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
