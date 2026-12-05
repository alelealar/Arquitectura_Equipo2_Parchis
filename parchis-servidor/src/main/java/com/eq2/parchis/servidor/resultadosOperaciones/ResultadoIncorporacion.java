package com.eq2.parchis.servidor.resultadosOperaciones;

import com.eq2.parchis.comunes.dtos.FichaIncorporadaDTO;
import com.eq2.parchis.comunes.dtos.TurnoCambiadoDTO;

public class ResultadoIncorporacion {

    private final FichaIncorporadaDTO fichaIncorporada;
    private final TurnoCambiadoDTO turnoCambiado;

    public ResultadoIncorporacion(FichaIncorporadaDTO fichaIncorporada, TurnoCambiadoDTO turnoCambiado) {
        this.fichaIncorporada = fichaIncorporada;
        this.turnoCambiado = turnoCambiado;
    }

    public FichaIncorporadaDTO getFichaIncorporada() {
        return fichaIncorporada;
    }

    public TurnoCambiadoDTO getTurnoCambiado() {
        return turnoCambiado;
    }

    public boolean huboCambioTurno() {
        return turnoCambiado != null;
    }
}