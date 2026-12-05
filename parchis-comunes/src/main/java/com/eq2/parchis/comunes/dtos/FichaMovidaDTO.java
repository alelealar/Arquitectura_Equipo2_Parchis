package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * Resultado de mover una ficha: todas las fichas que cambiaron de lugar
 * (la movida y, si hubo captura, la rival) y las fichas que aún se pueden
 * mover si al jugador le queda un movimiento.
 */
public class FichaMovidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final Long idJugador;
    private final Long idFicha;
    private final int valorUsado;
    private final List<FichaDTO> fichasCambiadas;
    private final List<FichaDTO> fichasMovibles;

    public FichaMovidaDTO(Long idPartida, Long idJugador, Long idFicha, int valorUsado,
                          List<FichaDTO> fichasCambiadas, List<FichaDTO> fichasMovibles) {
        this.idPartida = idPartida;
        this.idJugador = idJugador;
        this.idFicha = idFicha;
        this.valorUsado = valorUsado;
        this.fichasCambiadas = List.copyOf(fichasCambiadas);
        this.fichasMovibles = List.copyOf(fichasMovibles);
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public Long getIdJugador() {
        return idJugador;
    }

    public Long getIdFicha() {
        return idFicha;
    }

    public int getValorUsado() {
        return valorUsado;
    }

    public List<FichaDTO> getFichasCambiadas() {
        return fichasCambiadas;
    }

    public List<FichaDTO> getFichasMovibles() {
        return fichasMovibles;
    }
}
