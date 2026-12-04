package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.SolicitudAnfitrionDTO;

import java.util.Objects;

/**
 * Avisa al anfitrión que un jugador pide entrar (H3).
 */
public class SolicitudAnfitrionEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final SolicitudAnfitrionDTO dto;

    public SolicitudAnfitrionEvento(SolicitudAnfitrionDTO dto, Long idConexionAnfitrion) {
        this.dto = dto;
        setIdConexionDestino(Objects.requireNonNull(idConexionAnfitrion));
    }

    public SolicitudAnfitrionDTO getDto() {
        return dto;
    }
}
