package com.eq2.parchis.comunes.eventos;

import java.util.Objects;

/**
 * Informa al anfitrión por qué no se pudo iniciar la partida (H3).
 */
public class InicioRechazadoEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final String motivo;

    public InicioRechazadoEvento(String motivo, Long idConexionDestino) {
        this.motivo = motivo;
        setIdConexionDestino(Objects.requireNonNull(idConexionDestino));
    }

    public String getMotivo() {
        return motivo;
    }
}
