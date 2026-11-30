package com.parchis.comunes.eventos;

public class EliminarPartidaEvent extends EventoBase {
    private String idPartida;

    public EliminarPartidaEvent(String idPartida) {
        this.idPartida = idPartida;
    }

    public EliminarPartidaEvent(String idEvento, long timestamp, String idPartida) {
        super(idEvento, timestamp);
        this.idPartida = idPartida;
    }

    public String getIdPartida() {
        return idPartida;
    }
}
