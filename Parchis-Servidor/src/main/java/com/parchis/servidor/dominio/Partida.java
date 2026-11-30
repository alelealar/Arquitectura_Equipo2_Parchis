package com.parchis.servidor.dominio;

import com.parchis.comunes.dto.ConfiguracionDTO;
import java.util.UUID;

/** Partida creada por el anfitrión y guardada en el servidor. */
public class Partida {
    private String idPartida;
    private EstadoPartida estadoPartida;
    private ConfiguracionPartida config;
    private Tablero tablero;

    public synchronized String crear(ConfiguracionDTO datos) {
        if (idPartida != null) {
            throw new IllegalStateException("La partida ya fue creada.");
        }
        config = new ConfiguracionPartida(datos);
        idPartida = UUID.randomUUID().toString();
        tablero = new Tablero(config.getCantidadFichas());
        estadoPartida = EstadoPartida.EN_ESPERA;
        return idPartida;
    }

    public synchronized void descartar() {
        if (estadoPartida != EstadoPartida.EN_ESPERA) {
            throw new IllegalStateException("Solo puedes borrar partidas en espera.");
        }
        estadoPartida = EstadoPartida.DESCARTADA;
    }

    public String getIdPartida() {
        return idPartida;
    }

    public synchronized EstadoPartida getEstadoPartida() {
        return estadoPartida;
    }

    public ConfiguracionPartida getConfig() {
        return config;
    }

    public Tablero getTablero() {
        return tablero;
    }
}
