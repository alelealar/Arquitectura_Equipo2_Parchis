package com.eq2.parchis.servidor.resultadosOperaciones;

import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;
import com.eq2.parchis.comunes.dtos.TurnoCambiadoDTO;

/**
 * Resultado de mover una ficha: lo que ven todos y, si ocurrió, el cambio de turno.
 */
public class ResultadoMovimiento {

    private final FichaMovidaDTO fichaMovida;
    private final TurnoCambiadoDTO turnoCambiado;

    public ResultadoMovimiento(FichaMovidaDTO fichaMovida, TurnoCambiadoDTO turnoCambiado) {
        this.fichaMovida = fichaMovida;
        this.turnoCambiado = turnoCambiado;
    }

    public FichaMovidaDTO getFichaMovida() {
        return fichaMovida;
    }

    public TurnoCambiadoDTO getTurnoCambiado() {
        return turnoCambiado;
    }

    public boolean huboCambioTurno() {
        return turnoCambiado != null;
    }
}
