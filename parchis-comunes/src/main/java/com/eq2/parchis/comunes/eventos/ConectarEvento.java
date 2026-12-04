package com.eq2.parchis.comunes.eventos;

import com.eq2.parchis.comunes.dtos.SolicitudConexionDTO;

/**
 * Solicitud de un jugador para entrar a la sala (H3).
 * Host y puerto solo los usa el ProxyCliente para abrir el socket; no viajan al servidor.
 */
public class ConectarEvento extends EventoDeCliente {

    private static final long serialVersionUID = 1L;

    private final SolicitudConexionDTO dto;
    private final transient String host;
    private final transient int puerto;

    public ConectarEvento(SolicitudConexionDTO dto, String host, int puerto) {
        this.dto = dto;
        this.host = host;
        this.puerto = puerto;
    }

    public SolicitudConexionDTO getDto() {
        return dto;
    }

    public String getHost() {
        return host;
    }

    public int getPuerto() {
        return puerto;
    }
}
