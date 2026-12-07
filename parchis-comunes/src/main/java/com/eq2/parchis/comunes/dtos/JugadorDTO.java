package com.eq2.parchis.comunes.dtos;

import com.eq2.parchis.comunes.enums.ColorJugador;

import java.io.Serializable;
import java.util.Objects;

/**
 * Datos públicos de un jugador de la sala.
 */
public class JugadorDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idJugador;
    private final String nombre;
    private final ColorJugador color;
    private final String avatar;
    private final ColorJugador colorPersonalizado;

    public JugadorDTO(Long idJugador,
                      String nombre,
                      ColorJugador color) {

        this(idJugador, nombre, color, null, color);
    }

    public JugadorDTO(Long idJugador,
                      String nombre,
                      ColorJugador color,
                      String avatar) {

        this(idJugador, nombre, color, avatar, color);
    }

    public JugadorDTO(Long idJugador, String nombre, ColorJugador color, String avatar, ColorJugador colorPersonalizado) {
        this.idJugador = idJugador;
        this.nombre = nombre;
        this.color = color;
        this.avatar = avatar;
        this.colorPersonalizado = colorPersonalizado;
    }

    public Long getIdJugador() {
        return idJugador;
    }

    public String getNombre() {
        return nombre;
    }

    public ColorJugador getColor() {
        return color;
    }

    public String getAvatar() {
        return avatar;
    }

    public ColorJugador getColorPersonalizado() {
        return colorPersonalizado != null ? colorPersonalizado : color;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof JugadorDTO otro && Objects.equals(idJugador, otro.idJugador);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(idJugador);
    }

    @Override
    public String toString() {
        return nombre + " (" + color + ")";
    }
}