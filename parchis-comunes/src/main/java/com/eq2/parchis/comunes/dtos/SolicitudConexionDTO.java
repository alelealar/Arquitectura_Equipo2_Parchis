package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

/**
 * Datos con los que un jugador pide entrar a la sala (H3).
 */
public class SolicitudConexionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombre;

    public SolicitudConexionDTO(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }
}
