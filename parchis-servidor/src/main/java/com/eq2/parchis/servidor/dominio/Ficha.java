package com.eq2.parchis.servidor.dominio;

import com.eq2.parchis.comunes.enums.EstadoFicha;

/**
 * Representa una ficha de juego dentro de la partida de Parchís.
 * Mantiene el registro de su identificador, su estado actual dentro del juego
 * y el conteo acumulado de casillas/pasos recorridos.
 *
 */
public class Ficha {

    /** Identificador único de la ficha. */
    private Long idFicha;

    /** Estado actual de la ficha (EN_BASE, EN_TABLERO, EN_PASILLO, EN_META). */
    private EstadoFicha estadoFicha;

    /** Cantidad total de pasos o casillas que ha avanzado la ficha en la partida. */
    private int pasosDados;

    /** Referencia a la casilla actual donde se encuentra la ficha en el tablero. */
    private Casilla casillaActual;

    /** Referencias al jugador*/
    private Jugador jugador;

    /**
     * Constructor por defecto.
     * Inicializa la ficha en la base con 0 pasos recorridos.
     */
    public Ficha() {
        this.estadoFicha = EstadoFicha.EN_BASE;
        this.pasosDados = 0;
        this.casillaActual = null;
    }

    /**
     * Constructor que inicializa una ficha con su identificador
     * y el jugador al que pertenece.
     */
    public Ficha(Long idFicha, Jugador jugador) {
        this();
        this.idFicha = idFicha;
        this.jugador = jugador;
    }

    /**
     * Constructor que permite establecer el estado
     * y los pasos iniciales de una ficha.
     */
    public Ficha(Long idFicha, EstadoFicha estadoFicha, int pasosDados) {
        this();
        this.idFicha = idFicha;
        setEstadoFicha(estadoFicha);
        setPasosDados(pasosDados);
    }

    /**
     * Obtiene el identificador único de la ficha.
     *
     * @return ID de la ficha.
     */
    public Long getIdFicha() {
        return idFicha;
    }

    /**
     * Asigna o modifica el identificador de la ficha.
     *
     * @param idFicha Nuevo ID a asignar.
     */
    public void setIdFicha(Long idFicha) {
        this.idFicha = idFicha;
    }

    /**
     * Obtiene el estado actual de la ficha.
     *
     * @return El estado de tipo {@link EstadoFicha}.
     */
    public EstadoFicha getEstado() {
        return estadoFicha;
    }

    public void setEstadoFicha(EstadoFicha estadoFicha) {
        if (estadoFicha == null) {
            throw new IllegalArgumentException("El estado de la ficha no puede ser nulo");
        }
        this.estadoFicha = estadoFicha;
    }

    /**
     * Obtiene la cantidad de pasos que ha recorrido la ficha.
     *
     * @return El número de pasos acumulados.
     */
    public int getPasosDados() {
        return pasosDados;
    }

    public void setPasosDados(int pasosDados) {
        if (pasosDados < 0) {
            throw new IllegalArgumentException("La cantidad de pasos no puede ser negativa");
        }
        this.pasosDados = pasosDados;
    }

    /**
     * Obtiene la casilla actual donde se ubica la ficha.
     *
     * @return La casilla ocupada.
     */
    public Casilla getCasillaActual() {
        return casillaActual;
    }

    /**
     * Asigna la casilla actual de la ficha.
     *
     * @param casillaActual Casilla a asignar.
     */
    public void setCasillaActual(Casilla casillaActual) {
        this.casillaActual = casillaActual;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public void setJugador(Jugador jugador) {
        this.jugador = jugador;
    }

    /**
     * Cambia la posición de la ficha a una nueva casilla dentro del tablero.
     *
     * @param casilla Nueva casilla a la que se desplaza la ficha.
     */
    public void cambiarPosicion(Casilla casilla) {
        setCasillaActual(casilla);
    }

    /**
     * Actualiza el estado actual en el que se encuentra la ficha.
     *
     * @param estadoFicha Nuevo estado a asignar a la ficha.
     */
    public void cambiarEstado(EstadoFicha estadoFicha) {
        setEstadoFicha(estadoFicha);
    }
}
