package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.JugadorDTO;

import java.util.Objects;

/**
 * Avisa a un jugador de la sala que entró uno nuevo (H3).
 */
public class JugadorUnidoEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final JugadorDTO dto;

    public JugadorUnidoEvento(JugadorDTO dto, Long idConexionDestino) {
        this.dto = dto;
        setIdConexionDestino(Objects.requireNonNull(idConexionDestino));
    }

    public JugadorDTO getDto() {
        return dto;
    }
}
