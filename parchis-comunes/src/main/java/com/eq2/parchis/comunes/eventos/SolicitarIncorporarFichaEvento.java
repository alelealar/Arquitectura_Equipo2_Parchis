package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.SolicitudIncorporarFichaDTO;

/**
 * Evento enviado por el cliente para solicitar
 * la incorporación de una ficha al tablero.
 */
public class SolicitarIncorporarFichaEvento extends EventoDeCliente {

    private static final long serialVersionUID = 1L;

    private final SolicitudIncorporarFichaDTO dto;

    public SolicitarIncorporarFichaEvento(SolicitudIncorporarFichaDTO dto) {
        this.dto = dto;
    }

    public SolicitudIncorporarFichaDTO getDto() {
        return dto;
    }
}