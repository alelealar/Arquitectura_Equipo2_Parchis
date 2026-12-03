package com.eq2.parchis.comunes.dtos;

import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;

import java.io.Serializable;

public class FichaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idFicha;
    private final Long idJugador;
    private final ColorJugador color;
    private final EstadoFicha estado;
    private final int pasosDados;
    private final Integer numeroCasilla;

    public FichaDTO(Long idFicha, Long idJugador, ColorJugador color, EstadoFicha estado, int pasosDados, Integer numeroCasilla) {
        this.idFicha = idFicha;
        this.idJugador = idJugador;
        this.color = color;
        this.estado = estado;
        this.pasosDados = pasosDados;
        this.numeroCasilla = numeroCasilla;
    }

    public Long getIdFicha() {
        return idFicha;
    }

    public Long getIdJugador() {
        return idJugador;
    }

    public ColorJugador getColor() {
        return color;
    }

    public EstadoFicha getEstado() {
        return estado;
    }

    public int getPasosDados() {
        return pasosDados;
    }

    public Integer getNumeroCasilla() {
        return numeroCasilla;
    }
}