package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.IncorporacionRechazadaDTO;
import java.util.Objects;

/**
 * Notifica al cliente solicitante que la
 * incorporación de su ficha fue rechazada.
 */
public class IncorporacionRechazadaEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final IncorporacionRechazadaDTO dto;

    public IncorporacionRechazadaEvento(IncorporacionRechazadaDTO dto, Long idConexionDestino) {
        this.dto = dto;
        setIdConexionDestino(Objects.requireNonNull(idConexionDestino));
    }

    public IncorporacionRechazadaDTO getDto() {
        return dto;
    }
}