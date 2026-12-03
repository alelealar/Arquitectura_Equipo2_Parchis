package com.eq2.parchis.servidor.dominio;

/**
 * Representa los parámetros de configuración definidos por el anfitrión
 * antes de iniciar una partida de Parchís.
 *
 */
public class ConfiguracionPartida {

    /** Cantidad de fichas asignadas a cada jugador (entre 1 y 4). */
    private int fichasPorJugador;

    /** Cantidad de casillas seguras distribuidas por cada ala del tablero. */
    private int casillasSegurasPorAla;

    /** Posición relativa de la casilla de salida dentro de cada ala del tablero. */
    private int numCasillaSalidaPorAla;

    /** Valor requerido en el dado para sacar una ficha desde la base. */
    private int valorParaSalirBase;

    public ConfiguracionPartida() {
        this(4, 4, 5, 5);
    }

    public ConfiguracionPartida(int fichasPorJugador, int casillasSegurasPorAla, int numCasillaSalidaPorAla, int valorParaSalirBase) {
        setFichasPorJugador(fichasPorJugador);
        setCasillasSegurasPorAla(casillasSegurasPorAla);
        setNumCasillaSalidaPorAla(numCasillaSalidaPorAla);
        setValorParaSalirBase(valorParaSalirBase);
    }

    public int getFichasPorJugador() {
        return fichasPorJugador;
    }

    public void setFichasPorJugador(int fichasPorJugador) {
        if (fichasPorJugador < 1 || fichasPorJugador > 4) {
            throw new IllegalArgumentException("La cantidad de fichas debe estar entre 1 y 4");
        }
        this.fichasPorJugador = fichasPorJugador;
    }

    public int getCasillasSegurasPorAla() {
        return casillasSegurasPorAla;
    }

    public void setCasillasSegurasPorAla(int casillasSegurasPorAla) {
        if (casillasSegurasPorAla < 0 || casillasSegurasPorAla > 16) {
            throw new IllegalArgumentException("Cantidad de casillas seguras no válida");
        }
        this.casillasSegurasPorAla = casillasSegurasPorAla;
    }

    public int getNumCasillaSalidaPorAla() {
        return numCasillaSalidaPorAla;
    }

    public void setNumCasillaSalidaPorAla(int numCasillaSalidaPorAla) {
        if (numCasillaSalidaPorAla < 1 || numCasillaSalidaPorAla > 17) {
            throw new IllegalArgumentException("La posición de salida debe estar entre 1 y 17");
        }
        this.numCasillaSalidaPorAla = numCasillaSalidaPorAla;
    }

    public int getValorParaSalirBase() {
        return valorParaSalirBase;
    }

    public void setValorParaSalirBase(int valorParaSalirBase) {
        if (valorParaSalirBase < 1 || valorParaSalirBase > 6) {
            throw new IllegalArgumentException("El valor para salir debe estar entre 1 y 6");
        }
        this.valorParaSalirBase = valorParaSalirBase;
    }
}
