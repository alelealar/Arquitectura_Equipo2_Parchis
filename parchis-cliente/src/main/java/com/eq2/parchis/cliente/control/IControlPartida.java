package com.eq2.parchis.cliente.control;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.TurnoCambiadoDTO;
import com.eq2.parchis.comunes.dtos.PenalizacionDTO;
import com.eq2.parchis.comunes.dtos.LanzamientoRechazadoDTO;
import com.eq2.parchis.comunes.dtos.MovimientoRechazadoDTO;
import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;
import com.eq2.parchis.comunes.dtos.FichaIncorporadaDTO;
import com.eq2.parchis.comunes.dtos.IncorporacionRechazadaDTO;
import com.eq2.parchis.comunes.dtos.PartidaFinalizadaDTO;

/**
 * Contrato del controlador de la partida.
 */
public interface IControlPartida {

    // Solicitudes provenientes de la vista.
    void solicitarLanzarDado();

    // Respuestas provenientes del servidor.
    void procesarDadoLanzado(DadoLanzadoDTO dto);
    void procesarTurnoCambiado(TurnoCambiadoDTO dto);
    void procesarPenalizacion(PenalizacionDTO dto);
    void procesarLanzamientoRechazado(LanzamientoRechazadoDTO dto);

    // Movimiento de fichas.
    void solicitarMoverFicha(Long idFicha);
    void procesarFichaMovida(FichaMovidaDTO dto);
    void procesarMovimientoRechazado(MovimientoRechazadoDTO dto);
    // H7- Incorporar ficha
    void solicitarIncorporarFicha(Long idFicha);
    void procesarFichaIncorporada(FichaIncorporadaDTO dto);
    void procesarIncorporacionRechazada(IncorporacionRechazadaDTO dto);

    //finalizar partida
    void procesarPartidaFinalizada(PartidaFinalizadaDTO dto);

}
