package com.parchis.comunes.dto;

/** Guarda los datos que se envían para configurar la partida. */
public class ConfiguracionDTO {
    private String nombreSala;
    private int cantidadFichas;
    private int casillasSeguras;
    private int numDadoSalida;

    public ConfiguracionDTO(String nombreSala, int cantidadFichas, int casillasSeguras, int numDadoSalida) {
        this.nombreSala = nombreSala;
        this.cantidadFichas = cantidadFichas;
        this.casillasSeguras = casillasSeguras;
        this.numDadoSalida = numDadoSalida;
    }

    public String getNombreSala() {
        return nombreSala;
    }

    public void setNombreSala(String nombreSala) {
        this.nombreSala = nombreSala;
    }

    public int getCantidadFichas() {
        return cantidadFichas;
    }

    public void setCantidadFichas(int cantidadFichas) {
        this.cantidadFichas = cantidadFichas;
    }

    public int getCasillasSeguras() {
        return casillasSeguras;
    }

    public void setCasillasSeguras(int casillasSeguras) {
        this.casillasSeguras = casillasSeguras;
    }

    public int getNumDadoSalida() {
        return numDadoSalida;
    }

    public void setNumDadoSalida(int numDadoSalida) {
        this.numDadoSalida = numDadoSalida;
    }
}
