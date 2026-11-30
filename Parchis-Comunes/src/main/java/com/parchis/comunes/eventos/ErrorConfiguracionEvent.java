package com.parchis.comunes.eventos;

public class ErrorConfiguracionEvent extends EventoBase {
    private String mensajeError;

    public ErrorConfiguracionEvent(String mensajeError) {
        this.mensajeError = mensajeError;
    }

    public ErrorConfiguracionEvent(String idEvento, long timestamp, String mensajeError) {
        super(idEvento, timestamp);
        this.mensajeError = mensajeError;
    }

    public String getMensajeError() {
        return mensajeError;
    }
}
