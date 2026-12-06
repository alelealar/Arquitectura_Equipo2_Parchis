package com.eq2.parchis.comunes.eventos;

import java.util.Objects;

/** Comunica al cliente que no pudo abrirse o mantenerse la conexión con el servidor. */
public class FalloConexionEvento extends EventoDeServidor {
    private static final long serialVersionUID = 1L;

    private final String mensaje;

    public FalloConexionEvento(String mensaje) {
        this.mensaje = Objects.requireNonNull(mensaje);
    }

    public String getMensaje() {
        return mensaje;
    }
}
