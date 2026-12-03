package com.eq2.parchis.servidor.dominio;

import com.eq2.parchis.comunes.enums.EstadoTurno;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa el turno que realiza un jugador durante el desarrollo de una partida de Parchís.
 * Controla la cantidad de lanzamientos ejecutados y pendientes, la lista de valores de dados
 * por mover, la última ficha desplazada y el cambio de estados en la jugada.
 *
 */
public class Turno {

    /** Cantidad máxima de lanzamientos de dado permitidos consecutivamente en un mismo turno. */
    public static final int MAX_LANZAMIENTOS = 3;

    /** Lanzamientos que el jugador tiene pendientes por realizar. */
    private int lanzamientosPendientes;

    /** Lanzamientos que ya ha realizado el jugador en el turno actual. */
    private int lanzamientosRealizados;

    /** Lista con los valores de dados obtenidos pendientes por aplicar en el tablero. */
    private List<Integer> movimientosPendientes;

    /** Estado actual en el que se encuentra el turno del jugador. */
    private EstadoTurno estadoTurno;

    /** Referencia a la última ficha que el jugador desplazó durante el turno. */
    private Ficha ultimaFichaMovida;

    /** Jugador al que le corresponde el turno actual. */
    private Jugador jugadorActual;

    /**
     * Constructor que inicializa un turno con valores por defecto para un jugador.
     *
     * @param jugador Jugador al que se le asigna el turno.
     */
    public Turno(Jugador jugador) {
        this.lanzamientosPendientes = 1;
        this.lanzamientosRealizados = 0;
        this.movimientosPendientes = new ArrayList<>();
        this.estadoTurno = EstadoTurno.ESPERANDO_DADO;
        this.ultimaFichaMovida = null;
        this.jugadorActual = jugador;
    }

    /**
     * Reinicia el turno a sus valores por defecto y lo asigna al siguiente jugador.
     * @param nuevoJugador Jugador que toma el control del nuevo turno.
     */
    public void reiniciarTurno(Jugador nuevoJugador) {
        this.lanzamientosPendientes = 1;
        this.lanzamientosRealizados = 0;
        this.movimientosPendientes.clear();
        this.estadoTurno = EstadoTurno.ESPERANDO_DADO;
        this.ultimaFichaMovida = null;
        this.jugadorActual = nuevoJugador;
    }

    public void cancelarTurno() {
        this.lanzamientosPendientes = 0;
        this.lanzamientosRealizados = 0;
        this.movimientosPendientes.clear();
        this.ultimaFichaMovida = null;
        this.estadoTurno = EstadoTurno.TURNO_FINALIZADO;
    }

    public void registrarLanzamiento() {
        if (lanzamientosPendientes <= 0 || lanzamientosRealizados >= MAX_LANZAMIENTOS) {
            return;
        }
        this.lanzamientosRealizados++;
        this.lanzamientosPendientes--;
    }

    public void agregarMovimiento(int valorDado) {
        if (valorDado > 0) {
            this.movimientosPendientes.add(valorDado);
        }
    }

    public void bonificarLanzamiento() {
        if (lanzamientosRealizados + lanzamientosPendientes < MAX_LANZAMIENTOS) {
            this.lanzamientosPendientes++;
        }
    }


    public boolean aplicarMovimiento(int valorDado) {
        boolean removido = this.movimientosPendientes.remove(Integer.valueOf(valorDado));
        if (!removido) {
            return false;
        }
        if (this.movimientosPendientes.isEmpty() && this.lanzamientosPendientes == 0) {
            this.estadoTurno = EstadoTurno.TURNO_FINALIZADO;
        } else if (this.movimientosPendientes.isEmpty() && this.lanzamientosPendientes > 0) {
            this.estadoTurno = EstadoTurno.ESPERANDO_DADO;
        }
        return true;
    }

    /**
     * Indica si el jugador todavía tiene lanzamientos
     * o movimientos pendientes durante su turno.
     *
     * @return true si existen acciones pendientes,
     *         false en caso contrario.
     */
    public boolean tieneAccionesPendientes() {
        return this.lanzamientosPendientes > 0 || !this.movimientosPendientes.isEmpty();
    }

    // GETTERS Y SETTERS

    /**
     * Obtiene la cantidad de tiradas pendientes que le quedan al jugador en este turno.
     *
     * @return Número de lanzamientos pendientes.
     */
    public int getLanzamientosPendientes() {
        return lanzamientosPendientes;
    }

    /**
     * Asigna la cantidad de lanzamientos pendientes disponibles.
     *
     * @param lanzamientosPendientes Nuevo número de tiradas pendientes.
     */
    public void setLanzamientosPendientes(int lanzamientosPendientes) {
        this.lanzamientosPendientes = lanzamientosPendientes;
    }

    /**
     * Obtiene el número de lanzamientos ejecutados en el turno actual.
     *
     * @return Cantidad de lanzamientos realizados.
     */
    public int getLanzamientosRealizados() {
        return lanzamientosRealizados;
    }

    /**
     * Define el conteo de lanzamientos que han sido realizados.
     *
     * @param lanzamientosRealizados Cantidad a establecer.
     */
    public void setLanzamientosRealizados(int lanzamientosRealizados) {
        this.lanzamientosRealizados = lanzamientosRealizados;
    }

    /**
     * Obtiene la lista de valores de dados que están pendientes por aplicar en movimientos.
     *
     * @return Lista de enteros con los puntos acumulados por mover.
     */
    public List<Integer> getMovimientosPendientes() {
        return movimientosPendientes;
    }

    /**
     * Asigna la lista de valores de dados pendientes por mover.
     *
     * @param movimientosPendientes Nueva lista de enteros con puntos por aplicar.
     */
    public void setMovimientosPendientes(List<Integer> movimientosPendientes) {
        this.movimientosPendientes = movimientosPendientes;
    }

    /**
     * Obtiene el estado actual del turno.
     *
     * @return El estado de tipo {@link EstadoTurno}.
     */
    public EstadoTurno getEstadoTurno() {
        return estadoTurno;
    }

    /**
     * Modifica el estado actual en el que se encuentra el turno.
     *
     * @param estadoTurno Nuevo estado del turno.
     */
    public void setEstadoTurno(EstadoTurno estadoTurno) {
        this.estadoTurno = estadoTurno;
    }

    /**
     * Obtiene la última ficha que fue desplazada dentro de este turno.
     *
     * @return La última {@link Ficha} movida, o {@code null} si no se ha movido ninguna.
     */
    public Ficha getUltimaFichaMovida() {
        return ultimaFichaMovida;
    }

    /**
     * Guarda la referencia de la última ficha movida en el turno.
     *
     * @param ultimaFichaMovida Ficha recién desplazada.
     */
    public void setUltimaFichaMovida(Ficha ultimaFichaMovida) {
        this.ultimaFichaMovida = ultimaFichaMovida;
    }

    /**
     * Obtiene al jugador que posee el turno activo.
     *
     * @return El {@link Jugador} en turno.
     */
    public Jugador getJugadorActual() {
        return jugadorActual;
    }

    /**
     * Asigna al jugador propietario del turno.
     *
     * @param jugadorActual Jugador a establecer.
     */
    public void setJugadorActual(Jugador jugadorActual) {
        this.jugadorActual = jugadorActual;
    }

}