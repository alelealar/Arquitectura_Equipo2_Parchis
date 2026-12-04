package com.eq2.parchis.servidor.resultadosOperaciones;

import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;

import java.util.List;

/**
 * Resultado de iniciar la partida: los datos de arranque y
 * las conexiones de los jugadores que deben recibirlos (H3).
 */
public class ResultadoInicio {

    private final PartidaIniciadaDTO partida;
    private final List<Long> conexionesJugadores;

    public ResultadoInicio(PartidaIniciadaDTO partida, List<Long> conexionesJugadores) {
        this.partida = partida;
        this.conexionesJugadores = List.copyOf(conexionesJugadores);
    }

    public PartidaIniciadaDTO getPartida() {
        return partida;
    }

    public List<Long> getConexionesJugadores() {
        return conexionesJugadores;
    }
}
