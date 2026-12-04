package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * Datos con los que arranca la partida: jugadores en orden de turno
 * y quién tiene el primer turno (H3).
 */
public class PartidaIniciadaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final List<JugadorDTO> jugadores;
    private final Long idJugadorEnTurno;

    public PartidaIniciadaDTO(Long idPartida, List<JugadorDTO> jugadores, Long idJugadorEnTurno) {
        this.idPartida = idPartida;
        this.jugadores = List.copyOf(jugadores);
        this.idJugadorEnTurno = idJugadorEnTurno;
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
}
