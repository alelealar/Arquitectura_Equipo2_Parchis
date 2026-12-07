package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.enums.EstadoPartida;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.dominio.Turno;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GestorTurno implements IGestorTurno {

    private static final int MAX_JUGADORES = 4;

    private final Map<Long, Boolean> confirmacionesListo = new HashMap<>();

    public synchronized void registrarConfirmacion(Partida partida, Long idJugador, boolean listo) {
        Objects.requireNonNull(idJugador, "idJugador no puede ser nulo");
        if (partida != null && partida.getEstadoPartida() != EstadoPartida.EN_ESPERA) {
            throw new IllegalStateException("Solo se puede confirmar inicio en espera.");
        }
        confirmacionesListo.put(idJugador, listo);
    }

    public synchronized boolean verificarTodosListos(Partida partida) {
        if (partida == null) {
            return false;
        }
        List<Jugador> jugadores = partida.getJugadores();
        if (jugadores == null || jugadores.isEmpty()) {
            return false;
        }
        if (jugadores.size() >= MAX_JUGADORES) {
            return true;
        }
        for (Jugador jugador : jugadores) {
            if (jugador == null || jugador.getIdJugador() == null) {
                return false;
            }
            if (!Boolean.TRUE.equals(confirmacionesListo.get(jugador.getIdJugador()))) {
                return false;
            }
        }
        return true;
    }

    public synchronized List<Jugador> asignarOrdenInicio(Partida partida) {
        if (partida == null) {
            return Collections.emptyList();
        }
        confirmacionesListo.clear();
        return partida.getJugadores();
    }

    public synchronized boolean estaListo(Long idJugador) {
        return idJugador != null && Boolean.TRUE.equals(confirmacionesListo.get(idJugador));
    }

    @Override
    public boolean esTurnoDelJugador(Partida partida, Long idJugador) {
        if (partida == null || idJugador == null) {
            return false;
        }
        Turno turno = partida.getTurnoActual();
        if (turno == null || turno.getJugadorActual() == null) {
            return false;
        }
        return Objects.equals(turno.getJugadorActual().getIdJugador(), idJugador);
    }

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