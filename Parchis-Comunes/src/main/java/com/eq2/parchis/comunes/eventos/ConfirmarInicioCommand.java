package com.eq2.parchis.comunes.eventos;

import java.util.Objects;

public class ConfirmarInicioCommand extends EventoDeCliente {

    private final Long idPartida;
    private final Long idJugador;
    private final boolean listo;

    public ConfirmarInicioCommand(Long idPartida, Long idJugador, boolean listo) {
        this.idPartida = idPartida;
        this.idJugador = Objects.requireNonNull(idJugador, "idJugador no puede ser nulo");
        this.listo = listo;
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public Long getIdJugador() {
        return idJugador;
    }

    public boolean isListo() {
        return listo;
    }
}