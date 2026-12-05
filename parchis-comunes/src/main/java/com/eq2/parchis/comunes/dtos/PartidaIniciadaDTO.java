package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * Datos con los que arranca la partida: jugadores en orden de turno,
 * quién tiene el primer turno y dónde está cada ficha.
 */
public class PartidaIniciadaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final List<JugadorDTO> jugadores;
    private final Long idJugadorEnTurno;
    private final List<FichaDTO> fichas;

    public PartidaIniciadaDTO(Long idPartida, List<JugadorDTO> jugadores, Long idJugadorEnTurno) {
        this(idPartida, jugadores, idJugadorEnTurno, List.of());
    }

    public PartidaIniciadaDTO(Long idPartida, List<JugadorDTO> jugadores, Long idJugadorEnTurno,
                              List<FichaDTO> fichas) {
        this.idPartida = idPartida;
        this.jugadores = List.copyOf(jugadores);
        this.idJugadorEnTurno = idJugadorEnTurno;
        this.fichas = List.copyOf(fichas);
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public List<JugadorDTO> getJugadores() {
        return jugadores;
    }

    public Long getIdJugadorEnTurno() {
        return idJugadorEnTurno;
    }

    public List<FichaDTO> getFichas() {
        return fichas;
    }
}
