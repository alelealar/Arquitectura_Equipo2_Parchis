package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * Estado de la sala que recibe un jugador al ser admitido (H3).
 */
public class SalaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final JugadorDTO jugadorLocal;
    private final JugadorDTO anfitrion;
    private final List<JugadorDTO> jugadores;

    public SalaDTO(Long idPartida, JugadorDTO jugadorLocal, JugadorDTO anfitrion, List<JugadorDTO> jugadores) {
        this.idPartida = idPartida;
        this.jugadorLocal = jugadorLocal;
        this.anfitrion = anfitrion;
        this.jugadores = List.copyOf(jugadores);
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public JugadorDTO getJugadorLocal() {
        return jugadorLocal;
    }

    public JugadorDTO getAnfitrion() {
        return anfitrion;
    }

    public List<JugadorDTO> getJugadores() {
        return jugadores;
    }
}
