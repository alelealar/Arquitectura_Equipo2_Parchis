package com.parchis.comunes.eventos;

public class PartidaEliminadaEvent extends EventoBase {
    private String idPartida;

    public PartidaEliminadaEvent(String idPartida) {
        this.idPartida = idPartida;
    }

    public PartidaEliminadaEvent(String idEvento, long timestamp, String idPartida) {
        super(idEvento, timestamp);
        this.idPartida = idPartida;
    }

    public String getIdPartida() {
        return idPartida;
    }
}
