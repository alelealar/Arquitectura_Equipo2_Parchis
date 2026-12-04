package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.SalaDTO;

import java.util.Objects;

/**
 * Confirma al jugador admitido su ingreso y le envía la sala (H3).
 */
public class IngresoConfirmadoEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final SalaDTO dto;

    public IngresoConfirmadoEvento(SalaDTO dto, Long idConexionDestino) {
        this.dto = dto;
        setIdConexionDestino(Objects.requireNonNull(idConexionDestino));
    }

    public SalaDTO getDto() {
        return dto;
    }
}
