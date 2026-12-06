package com.eq2.parchis.comunes.eventos;

import java.util.Objects;

/** Informa al anfitrión por qué el servidor no guardó la configuración. */
public class ConfiguracionRechazadaEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final String motivo;

    public ConfiguracionRechazadaEvento(String motivo, Long idConexionDestino) {
        this.motivo = Objects.requireNonNull(motivo);
        setIdConexionDestino(Objects.requireNonNull(idConexionDestino));
    }

    public String getMotivo() { return motivo; }
}
