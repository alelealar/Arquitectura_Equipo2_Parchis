package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.SolicitudMoverFichaDTO;

/**
 * El jugador en turno pide mover una de sus fichas.
 */
public class SolicitarMoverFichaEvento extends EventoDeCliente {

    private static final long serialVersionUID = 1L;

    private final SolicitudMoverFichaDTO dto;

    public SolicitarMoverFichaEvento(SolicitudMoverFichaDTO dto) {
        this.dto = dto;
    }

    public SolicitudMoverFichaDTO getDto() {
        return dto;
    }
}
