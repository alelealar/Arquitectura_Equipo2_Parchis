package com.parchis.comunes.eventos;

import java.util.UUID;

/** Datos que tienen en común todos los eventos del diagrama. */
public abstract class EventoBase {
    private String idEvento;
    private long timestamp;

    public EventoBase() {
        this.idEvento = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
    }

    public EventoBase(String idEvento, long timestamp) {
        this.idEvento = idEvento;
        this.timestamp = timestamp;
    }

    public String getIdEvento() {
        return idEvento;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
