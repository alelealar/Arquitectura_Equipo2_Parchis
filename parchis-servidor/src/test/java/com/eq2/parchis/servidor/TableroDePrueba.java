package com.eq2.parchis.servidor;

import com.eq2.parchis.servidor.dominio.Ficha;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.dominio.Tablero;

/**
 * Coloca fichas en el tablero con las reglas del dominio, para preparar pruebas.
 */
public final class TableroDePrueba {

    private TableroDePrueba() {
    }

    // Saca la ficha a su casilla de salida y la avanza los pasos indicados.
    public static void colocarFicha(Partida partida, Ficha ficha, int pasos) {
        Tablero tablero = partida.getTablero();
        tablero.incorporarFicha(ficha);
        if (pasos > 0) {
            tablero.moverFicha(ficha, pasos);
            tablero.evaluarCasillaDestino(ficha.getCasillaActual(), ficha);
        }
    }
}
