package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DadoLanzadoDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final Long idJugador;
    private final int resultadoDado;
    private final List<FichaDTO> fichasMovibles;

    public DadoLanzadoDTO(Long idPartida, Long idJugador, int resultadoDado, List<FichaDTO> fichasMovibles) {
        this.idPartida = idPartida;
        this.idJugador = idJugador;
        this.resultadoDado = resultadoDado;
        this.fichasMovibles = new ArrayList<>(fichasMovibles);
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public Long getIdJugador() {
        return idJugador;
    }

    public int getResultadoDado() {
        return resultadoDado;
    }

    public List<FichaDTO> getFichasMovibles() {
        return new ArrayList<>(fichasMovibles);
    }
}