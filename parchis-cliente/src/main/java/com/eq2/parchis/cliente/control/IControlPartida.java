package com.eq2.parchis.cliente.control;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.TurnoCambiadoDTO;
import com.eq2.parchis.comunes.dtos.PenalizacionDTO;
import com.eq2.parchis.comunes.dtos.LanzamientoRechazadoDTO;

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
}