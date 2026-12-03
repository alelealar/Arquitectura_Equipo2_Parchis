package com.eq2.parchis.servidor.resultadosOperaciones;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.PenalizacionDTO;
import com.eq2.parchis.comunes.dtos.TurnoCambiadoDTO;

/**
 * Agrupa los resultados generados por un lanzamiento.
 */
public class ResultadoLanzamiento {

    private final DadoLanzadoDTO dadoLanzado;
    private final PenalizacionDTO penalizacion;
    private final TurnoCambiadoDTO turnoCambiado;

    public ResultadoLanzamiento(DadoLanzadoDTO dadoLanzado, PenalizacionDTO penalizacion, TurnoCambiadoDTO turnoCambiado) {
        this.dadoLanzado = dadoLanzado;
        this.penalizacion = penalizacion;
        this.turnoCambiado = turnoCambiado;
    }

    public DadoLanzadoDTO getDadoLanzado() {
        return dadoLanzado;
    }

    public PenalizacionDTO getPenalizacion() {
        return penalizacion;
    }

    public TurnoCambiadoDTO getTurnoCambiado() {
        return turnoCambiado;
    }

    public boolean huboPenalizacion() {
        return penalizacion != null;
    }

    public boolean huboCambioTurno() {
        return turnoCambiado != null;
    }
}
