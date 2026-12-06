package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.ConfiguracionUsuarioRechazadaDTO;
import java.util.Objects;

/**
 * Notifica al cliente solicitante que su
 * configuración de usuario fue rechazada.
 *
 */
public class ConfigurarUsuarioRechazadoEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final ConfiguracionUsuarioRechazadaDTO dto;

    public ConfigurarUsuarioRechazadoEvento(ConfiguracionUsuarioRechazadaDTO dto, Long idConexionDestino) {

        this.dto = dto;
        setIdConexionDestino(Objects.requireNonNull(idConexionDestino));
    }

    public ConfiguracionUsuarioRechazadaDTO getDto() {
        return dto;
    }
}