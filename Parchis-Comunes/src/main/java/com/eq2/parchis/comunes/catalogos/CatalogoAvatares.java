package com.eq2.parchis.comunes.catalogos;

import java.util.List;

/**
 * Contiene los avatares disponibles para los jugadores.
 *
 */
public final class CatalogoAvatares {

    private static final List<String> AVATARES = List.of(
            "avatar_01",
            "avatar_02",
            "avatar_03",
            "avatar_04",
            "avatar_05",
            "avatar_06",
            "avatar_07",
            "avatar_08"
    );

    private CatalogoAvatares() {}

    public static List<String> obtenerAvatares() {
        return AVATARES;
    }

    public static boolean esValido(String avatar) {
        return avatar != null && AVATARES.contains(avatar);
    }

    public static String obtenerAvatarPorDefecto() {
        return AVATARES.getFirst();
    }
}