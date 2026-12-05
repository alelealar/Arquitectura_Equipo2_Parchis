package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * Resultado de mover una ficha: todas las fichas que cambiaron de lugar
 * (la movida y, si hubo captura, la rival), las fichas que aún se pueden
 * mover y el estado de captura / bono de 20 en la partida.
 */
public class FichaMovidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final Long idJugador;
    private final Long idFicha;
    private final int valorUsado;
    private final List<FichaDTO> fichasCambiadas;
    private final List<FichaDTO> fichasMovibles;
    private final boolean huboCaptura;
    private final Long idFichaCapturada;
    private final boolean bonoPendiente;
    private final Integer valorBono;
    private final boolean bonoPerdido;

    public FichaMovidaDTO(Long idPartida, Long idJugador, Long idFicha, int valorUsado,
                          List<FichaDTO> fichasCambiadas, List<FichaDTO> fichasMovibles) {
        this(idPartida, idJugador, idFicha, valorUsado, fichasCambiadas, fichasMovibles,
                false, null, false, null, false);
    }

    public FichaMovidaDTO(Long idPartida, Long idJugador, Long idFicha, int valorUsado,
                          List<FichaDTO> fichasCambiadas, List<FichaDTO> fichasMovibles,
                          boolean huboCaptura, Long idFichaCapturada,
                          boolean bonoPendiente, Integer valorBono, boolean bonoPerdido) {
        this.idPartida = idPartida;
        this.idJugador = idJugador;
        this.idFicha = idFicha;
        this.valorUsado = valorUsado;
        this.fichasCambiadas = List.copyOf(fichasCambiadas);
        this.fichasMovibles = List.copyOf(fichasMovibles);
        this.huboCaptura = huboCaptura;
        this.idFichaCapturada = idFichaCapturada;
        this.bonoPendiente = bonoPendiente;
        this.valorBono = valorBono;
        this.bonoPerdido = bonoPerdido;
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

    public boolean isHuboCaptura() {
        return huboCaptura;
    }

    public Long getIdFichaCapturada() {
        return idFichaCapturada;
    }

    public boolean isBonoPendiente() {
        return bonoPendiente;
    }

    public Integer getValorBono() {
        return valorBono;
    }

    public boolean isBonoPerdido() {
        return bonoPerdido;
    }
}