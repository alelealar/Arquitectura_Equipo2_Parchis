package com.parchis.comunes.eventos;

import com.parchis.comunes.dto.ConfiguracionDTO;

public class ConfigurarPartidaEvent extends EventoBase {
    private ConfiguracionDTO configuracion;

    public ConfigurarPartidaEvent(ConfiguracionDTO configuracion) {
        this.configuracion = configuracion;
    }

    public ConfigurarPartidaEvent(String idEvento, long timestamp, ConfiguracionDTO configuracion) {
        super(idEvento, timestamp);
        this.configuracion = configuracion;
    }

    public ConfiguracionDTO getConfiguracion() {
        return configuracion;
    }
}
