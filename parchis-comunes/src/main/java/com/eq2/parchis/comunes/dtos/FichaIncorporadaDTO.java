package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * Transporta el resultado de la incorporación
 * de una ficha al tablero.
 */
public class FichaIncorporadaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final Long idJugador;
    private final FichaDTO fichaIncorporada;
    private final FichaDTO fichaCapturada;
    private final List<FichaDTO> fichasMovibles;

    public FichaIncorporadaDTO(Long idPartida, Long idJugador, FichaDTO fichaIncorporada, FichaDTO fichaCapturada, List<FichaDTO> fichasMovibles) {
        this.idPartida = idPartida;
        this.idJugador = idJugador;
        this.fichaIncorporada = fichaIncorporada;
        this.fichaCapturada = fichaCapturada;
        this.fichasMovibles = List.copyOf(fichasMovibles);
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public Long getIdJugador() {
        return idJugador;
    }

    public FichaDTO getFichaIncorporada() {
        return fichaIncorporada;
    }

    public FichaDTO getFichaCapturada() {
        return fichaCapturada;
    }

    public List<FichaDTO> getFichasMovibles() {
        return fichasMovibles;
    }

    public boolean huboCaptura() {
        return fichaCapturada != null;
    }
}