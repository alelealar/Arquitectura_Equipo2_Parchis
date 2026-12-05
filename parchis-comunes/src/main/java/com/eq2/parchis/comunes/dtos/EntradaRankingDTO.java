package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

/**
 * Modela cada fila del marcador final (posición, jugador, color y puntaje) para poder serializarlo y enviarlo por red
 */
public class EntradaRankingDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Long idJugador;
    private final String nombre;
    private final String color;
    private final int puntaje;
    private final int posicion;

    public EntradaRankingDTO(Long idJugador, String nombre, String color, int puntaje, int posicion) {
        this.idJugador = idJugador;
        this.nombre = nombre;
        this.color = color;
        this.puntaje = puntaje;
        this.posicion = posicion;
    }

    public Long getIdJugador() {
        return idJugador;
    }

    public String getNombre() {
        return nombre;
    }

    public String getColor() {
        return color;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getPosicion() {
        return posicion;
    }
}
