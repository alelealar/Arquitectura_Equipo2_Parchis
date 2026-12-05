package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.MovimientoRechazadoDTO;

import java.util.Objects;

/**
 * Informa solo al jugador que lo pidió por qué no se movió su ficha.
 */
public class MovimientoRechazadoEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final MovimientoRechazadoDTO dto;

    public MovimientoRechazadoEvento(MovimientoRechazadoDTO dto, Long idConexionDestino) {
        this.dto = Objects.requireNonNull(dto);
        setIdConexionDestino(Objects.requireNonNull(idConexionDestino));
    }

    public MovimientoRechazadoDTO getDto() {
        return dto;
    }
}
