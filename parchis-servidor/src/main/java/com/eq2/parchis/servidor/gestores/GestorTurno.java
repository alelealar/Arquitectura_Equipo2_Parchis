package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.enums.EstadoPartida;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.dominio.Turno;

import java.util.Objects;

/**
 * Gestiona y valida las acciones relacionadas
 * con el turno de los jugadores de una partida.
 */
public class GestorTurno implements IGestorTurno{

    /**
     * Verifica si un jugador es el jugador
     * que actualmente tiene el turno.
     *
     * @param partida Partida que se está jugando.
     * @param idJugador Identificador del jugador.
     * @return true si el jugador tiene el turno.
     */
    @Override
    public boolean esTurnoDelJugador(Partida partida, Long idJugador) {
        if (partida == null || idJugador == null) {
            return false;
        }
        Turno turno = partida.getTurnoActual();
        if (turno == null || turno.getJugadorActual() == null) {
            return false;
        }
        return Objects.equals(turno.getJugadorActual().getIdJugador(), idJugador
        );
    }

    /**
     * Valida que el jugador pueda realizar
     * un lanzamiento de dado.
     *
     * @param partida Partida actual.
     * @param idJugador Identificador del jugador solicitante.
     */
    @Override
    public void validarLanzamiento(Partida partida, Long idJugador) {
        if (partida == null) {
            throw new IllegalStateException("La partida no existe.");
        }
        if (partida.getEstadoPartida() != EstadoPartida.EN_CURSO) {
            throw new IllegalStateException("La partida no se encuentra en curso.");
        }
        Turno turno = partida.getTurnoActual();
        if (turno == null || turno.getJugadorActual() == null) {
            throw new IllegalStateException("No existe un turno activo.");
        }
        if (!esTurnoDelJugador(partida, idJugador)) {
            throw new IllegalStateException("No es el turno del jugador.");
        }
        if (turno.getLanzamientosPendientes() <= 0) {
            throw new IllegalStateException("El jugador no tiene lanzamientos pendientes.");
        }
        if (!turno.getMovimientosPendientes().isEmpty()) {
            throw new IllegalStateException("El jugador tiene movimientos pendientes.");
        }
    }

    /**
     * Obtiene el identificador del jugador
     * que actualmente tiene el turno.
     *
     * @param partida Partida actual.
     * @return Identificador del jugador en turno.
     */
    @Override
    public Long obtenerIdJugadorActual(Partida partida) {
        if (partida == null || partida.getTurnoActual() == null || partida.getTurnoActual().getJugadorActual() == null) {
            return null;
        }
        return partida.getTurnoActual().getJugadorActual().getIdJugador();
    }

    @Override
    public void validarMovimiento(Partida partida, Long idJugador) {
        if (partida == null) {
            throw new IllegalStateException("La partida no existe.");
        }
        if (partida.getEstadoPartida() != EstadoPartida.EN_CURSO) {
            throw new IllegalStateException("La partida no se encuentra en curso.");
        }
        Turno turno = partida.getTurnoActual();
        if (turno == null || turno.getJugadorActual() == null) {
            throw new IllegalStateException("No existe un turno activo.");
        }
        if (!esTurnoDelJugador(partida, idJugador)) {
            throw new IllegalStateException("No es el turno del jugador.");
        }
        if (turno.getMovimientosPendientes().isEmpty()) {
            throw new IllegalStateException("No tienes movimientos pendientes; primero lanza el dado.");
        }
    }
}
