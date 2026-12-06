package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;
import java.util.List;

/**
 * Estado de la sala que recibe un jugador al ser admitido.
 */
public class SalaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long idPartida;
    private final JugadorDTO jugadorLocal;
    private final JugadorDTO anfitrion;
    private final List<JugadorDTO> jugadores;
    private final ConfiguracionPartidaDTO configuracion;

    public SalaDTO(Long idPartida, JugadorDTO jugadorLocal, JugadorDTO anfitrion, List<JugadorDTO> jugadores) {
        this(idPartida, jugadorLocal, anfitrion, jugadores, null);
    }

    public SalaDTO(Long idPartida, JugadorDTO jugadorLocal, JugadorDTO anfitrion,
                   List<JugadorDTO> jugadores, ConfiguracionPartidaDTO configuracion) {
        this.idPartida = idPartida;
        this.jugadorLocal = jugadorLocal;
        this.anfitrion = anfitrion;
        this.jugadores = List.copyOf(jugadores);
        this.configuracion = configuracion;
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

    public ConfiguracionPartidaDTO getConfiguracion() {
        return configuracion;
    }
}
