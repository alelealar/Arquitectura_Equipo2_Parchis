package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.servidor.dominio.Ficha;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;

import java.util.ArrayList;
import java.util.List;

/**
 * Convierte las fichas del dominio en DTOs para enviarlas a los clientes.
 */
public final class ConversorFichas {

    private ConversorFichas() {
    }

    public static FichaDTO aDTO(Ficha ficha) {
        Integer numeroCasilla = ficha.getCasillaActual() != null
                ? ficha.getCasillaActual().getNumeroCasilla() : null;
        return new FichaDTO(
                ficha.getIdFicha(),
                ficha.getJugador().getIdJugador(),
                ficha.getJugador().getColor(),
                ficha.getEstado(),
                ficha.getPasosDados(),
                numeroCasilla
        );
    }

    // Todas las fichas de la partida, en el orden de los jugadores.
    public static List<FichaDTO> todas(Partida partida) {
        List<FichaDTO> fichas = new ArrayList<>();
        for (Jugador jugador : partida.getOrdenJugadores()) {
            if (jugador.getFichas() != null) {
                jugador.getFichas().forEach(ficha -> fichas.add(aDTO(ficha)));
            }
        }
        return fichas;
    }
}
