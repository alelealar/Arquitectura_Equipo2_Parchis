package com.parchis.comunes.eventos;

import com.parchis.comunes.dto.ConfiguracionDTO;

public class PartidaConfiguradaEvent extends EventoBase {
    private String idPartida;
    private String infoConexion;
    private ConfiguracionDTO configuracion;

    public PartidaConfiguradaEvent(String idPartida, String infoConexion, ConfiguracionDTO configuracion) {
        this.idPartida = idPartida;
        this.infoConexion = infoConexion;
        this.configuracion = configuracion;
    }

    public PartidaConfiguradaEvent(String idEvento, long timestamp, String idPartida, String infoConexion, ConfiguracionDTO configuracion) {
        super(idEvento, timestamp);
        this.idPartida = idPartida;
        this.infoConexion = infoConexion;
        this.configuracion = configuracion;
    }

    public String getIdPartida() {
        return idPartida;
    }

    public String getInfoConexion() {
        return infoConexion;
    }

    public ConfiguracionDTO getConfiguracion() {
        return configuracion;
    }
}
