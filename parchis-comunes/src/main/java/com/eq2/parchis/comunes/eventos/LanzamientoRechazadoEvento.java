package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.LanzamientoRechazadoDTO;

/**
 * Evento que notifica al cliente que su solicitud
 * de lanzamiento de dado fue rechazada.
 */
public class LanzamientoRechazadoEvento extends EventoDeServidor {

    private static final long serialVersionUID = 1L;

    private final LanzamientoRechazadoDTO dto;

    public LanzamientoRechazadoEvento(
            LanzamientoRechazadoDTO dto,
            Long idConexionDestino) {

        this.dto = dto;

        if (idConexionDestino == null) {
            throw new IllegalArgumentException(
                    "La conexión de destino es obligatoria."
            );
        }

        setIdConexionDestino(idConexionDestino);
    }

    public LanzamientoRechazadoDTO getDto() {
        return dto;
    }
}