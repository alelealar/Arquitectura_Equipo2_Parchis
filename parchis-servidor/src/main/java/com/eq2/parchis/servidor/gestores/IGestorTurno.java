package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.servidor.dominio.Partida;

/**
 * Contrato para la gestión y validación
 * de los turnos de una partida.
 */
public interface IGestorTurno {

    boolean esTurnoDelJugador(Partida partida, Long idJugador);

    void validarLanzamiento(Partida partida, Long idJugador);

    Long obtenerIdJugadorActual(Partida partida);

    // Valida que el jugador pueda mover una ficha: su turno y un movimiento pendiente.
    void validarMovimiento(Partida partida, Long idJugador);
}