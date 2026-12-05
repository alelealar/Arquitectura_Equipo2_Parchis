package com.eq2.parchis.servidor.resultadosOperaciones;

import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;
import com.eq2.parchis.comunes.dtos.TurnoCambiadoDTO;
import com.eq2.parchis.comunes.dtos.PartidaFinalizadaDTO;

/**
 * Resultado de mover una ficha: lo que ven todos y, si ocurrió, el cambio de turno.
 */
public class ResultadoMovimiento {

    private final FichaMovidaDTO fichaMovida;
    private final TurnoCambiadoDTO turnoCambiado;
    private final PartidaFinalizadaDTO partidaFinalizada;

    public ResultadoMovimiento(FichaMovidaDTO fichaMovida, TurnoCambiadoDTO turnoCambiado) {
        this(fichaMovida, turnoCambiado, null);
    }

    public ResultadoMovimiento(FichaMovidaDTO fichaMovida, TurnoCambiadoDTO turnoCambiado,
                               PartidaFinalizadaDTO partidaFinalizada) {
        this.fichaMovida = fichaMovida;
        this.turnoCambiado = turnoCambiado;
        this.partidaFinalizada = partidaFinalizada;
    }

    public FichaMovidaDTO getFichaMovida() {
        return fichaMovida;
    }

    public TurnoCambiadoDTO getTurnoCambiado() {
        return turnoCambiado;
    }

    public PartidaFinalizadaDTO getPartidaFinalizada() {
        return partidaFinalizada;
    }

    public boolean huboCambioTurno() {
        return turnoCambiado != null;
    }

    public boolean partidaFinalizada() {
        return partidaFinalizada != null;
    }
}
