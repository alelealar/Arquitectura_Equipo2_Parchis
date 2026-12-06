package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.UsuarioConfiguradoDTO;

/**
 * Notifica que la configuración de un jugador
 * fue guardada correctamente.
 *
 */
public class UsuarioConfiguradoEvento
        extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final UsuarioConfiguradoDTO dto;

    public UsuarioConfiguradoEvento(UsuarioConfiguradoDTO dto) {
        this.dto = dto;
    }

    public UsuarioConfiguradoDTO getDto() {
        return dto;
    }
}