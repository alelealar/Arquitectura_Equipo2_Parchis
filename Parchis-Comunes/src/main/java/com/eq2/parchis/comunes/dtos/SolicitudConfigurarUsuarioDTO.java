package com.eq2.parchis.comunes.dtos;

import com.eq2.parchis.comunes.enums.ColorJugador;
import java.io.Serializable;

/**
 * Solicitud para modificar el color y avatar del jugador.
 *
 */
public class SolicitudConfigurarUsuarioDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final ColorJugador color;
    private final String avatar;

    public SolicitudConfigurarUsuarioDTO(Long idPartida, ColorJugador color, String avatar) {
        this.idPartida = idPartida;
        this.color = color;
        this.avatar = avatar;
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public ColorJugador getColor() {
        return color;
    }

    public String getAvatar() {
        return avatar;
    }
}