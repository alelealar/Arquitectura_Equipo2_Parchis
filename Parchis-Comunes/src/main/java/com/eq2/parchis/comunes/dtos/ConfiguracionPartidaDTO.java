package com.eq2.parchis.comunes.dtos;

import java.io.Serializable;

/** Parámetros que el anfitrión elige antes de iniciar la partida. */
public class ConfiguracionPartidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombreSala;
    private final int fichasPorJugador;
    private final int casillasSegurasPorAla;
    private final int valorParaSalirBase;

    public ConfiguracionPartidaDTO(String nombreSala, int fichasPorJugador,
                                   int casillasSegurasPorAla, int valorParaSalirBase) {
        this.nombreSala = nombreSala;
        this.fichasPorJugador = fichasPorJugador;
        this.casillasSegurasPorAla = casillasSegurasPorAla;
        this.valorParaSalirBase = valorParaSalirBase;
    }

    public String getNombreSala() { return nombreSala; }
    public int getFichasPorJugador() { return fichasPorJugador; }
    public int getCasillasSegurasPorAla() { return casillasSegurasPorAla; }
    public int getValorParaSalirBase() { return valorParaSalirBase; }
}
