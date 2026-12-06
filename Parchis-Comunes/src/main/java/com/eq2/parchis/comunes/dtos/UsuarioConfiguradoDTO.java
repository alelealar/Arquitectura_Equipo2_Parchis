package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

/**
 * Resultado exitoso de la configuración de un jugador.
 *
 */
public class UsuarioConfiguradoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final JugadorDTO jugador;

    public UsuarioConfiguradoDTO(Long idPartida, JugadorDTO jugador) {
        this.idPartida = idPartida;
        this.jugador = jugador;
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }
}