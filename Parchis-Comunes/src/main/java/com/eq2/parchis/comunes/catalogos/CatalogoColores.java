package com.eq2.parchis.comunes.catalogos;

import com.eq2.parchis.comunes.enums.ColorJugador;
import java.util.List;

/**
 * Administra los colores disponibles para el tablero
 * y la personalización de los jugadores.
 */
public final class CatalogoColores {

    private static final List<ColorJugador> COLORES_TABLERO = List.of(ColorJugador.ROJO, ColorJugador.AZUL, ColorJugador.AMARILLO, ColorJugador.VERDE);

    private static final List<ColorJugador> COLORES_PERSONALIZABLES = List.of(ColorJugador.values());

    private CatalogoColores() {}

    public static List<ColorJugador> obtenerColoresTablero() {
        return COLORES_TABLERO;
    }

    public static List<ColorJugador> obtenerColoresPersonalizables() {
        return COLORES_PERSONALIZABLES;
    }

    public static List<ColorJugador> obtenerColoresPreferencias() {
        return COLORES_PERSONALIZABLES;
    }

    public static boolean esColorTablero(ColorJugador color) {
        return color != null && COLORES_TABLERO.contains(color);
    }

    public static boolean esColorPersonalizable(ColorJugador color) {
        return color != null && COLORES_PERSONALIZABLES.contains(color);
    }

    public static boolean esColorPreferencia(ColorJugador color) {
        return esColorPersonalizable(color);
    }
}