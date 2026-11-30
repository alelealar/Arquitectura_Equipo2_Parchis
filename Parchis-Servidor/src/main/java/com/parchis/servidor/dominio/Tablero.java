package com.parchis.servidor.dominio;

/** Datos del tablero inicial. Los movimientos se agregan en otro caso de uso. */
public class Tablero {
    private int cantidadFichasPorJugador;

    public Tablero(int cantidadFichasPorJugador) {
        this.cantidadFichasPorJugador = cantidadFichasPorJugador;
    }

    public int getCantidadFichasPorJugador() {
        return cantidadFichasPorJugador;
    }
}
