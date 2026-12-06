package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

/**
 * Motivo por el cual se rechazó la configuración del usuario.
 *
 */
public class ConfiguracionUsuarioRechazadaDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Long idPartida;
    private final String motivo;

    public ConfiguracionUsuarioRechazadaDTO(Long idPartida, String motivo) {
        this.idPartida = idPartida;
        this.motivo = motivo;
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public String getMotivo() {
        return motivo;
    }
}