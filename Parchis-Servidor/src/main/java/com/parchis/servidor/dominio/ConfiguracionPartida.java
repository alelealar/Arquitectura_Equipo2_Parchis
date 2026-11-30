package com.parchis.servidor.dominio;

import com.parchis.comunes.dto.ConfiguracionDTO;

/** Configuración que conserva el servidor al crear una partida. */
public class ConfiguracionPartida {
    private String nombreSala;
    private int cantidadFichas;
    private int casillasSeguras;
    private int numDadoSalida;

    public ConfiguracionPartida(ConfiguracionDTO datos) {
        nombreSala = datos.getNombreSala().trim();
        cantidadFichas = datos.getCantidadFichas();
        casillasSeguras = datos.getCasillasSeguras();
        numDadoSalida = datos.getNumDadoSalida();

        if (nombreSala.isEmpty() || nombreSala.length() > 60) {
            throw new IllegalArgumentException("Escribe un nombre de sala de 1 a 60 caracteres.");
        }
        if (cantidadFichas < 3 || cantidadFichas > 6) {
            throw new IllegalArgumentException("Las fichas deben estar entre 3 y 6.");
        }
        if (casillasSeguras < 1 || casillasSeguras > 5) {
            throw new IllegalArgumentException("Las casillas seguras deben estar entre 1 y 5.");
        }
        if (numDadoSalida < 1 || numDadoSalida > 6) {
            throw new IllegalArgumentException("El dado de salida debe estar entre 1 y 6.");
        }
    }

    public String getNombreSala() {
        return nombreSala;
    }

    public int getCantidadFichas() {
        return cantidadFichas;
    }

    public int getCasillasSeguras() {
        return casillasSeguras;
    }

    public int getNumDadoSalida() {
        return numDadoSalida;
    }

    public ConfiguracionDTO toDTO() {
        return new ConfiguracionDTO(nombreSala, cantidadFichas, casillasSeguras, numDadoSalida);
    }
}
