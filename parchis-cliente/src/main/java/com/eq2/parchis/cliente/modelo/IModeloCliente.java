package com.eq2.parchis.cliente.modelo;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.dtos.TurnoCambiadoDTO;
import com.eq2.parchis.comunes.dtos.PenalizacionDTO;
import com.eq2.parchis.comunes.dtos.LanzamientoRechazadoDTO;

import java.util.List;

/**
 * Contrato del modelo del cliente.
 */
public interface IModeloCliente {

    // Observer
    void agregarObserver(IObservador observer);
    void eliminarObserver(IObservador observer);

    // Actualizaciones recibidas del servidor
    void actualizarDado(DadoLanzadoDTO dto);
    void actualizarTurno(TurnoCambiadoDTO dto);
    void aplicarPenalizacion(PenalizacionDTO dto);
    void registrarRechazo(LanzamientoRechazadoDTO dto);

    // Consultas del estado local
    Long getIdPartida();
    Long getIdJugadorLocal();
    Long getIdJugadorActual();
    Long getIdJugadorUltimoLanzamiento();
    int getResultadoDado();
    List<FichaDTO> getFichasMovibles();
    PenalizacionDTO getUltimaPenalizacion();
    String getUltimoError();
    boolean esMiTurno();
    boolean puedeLanzarDado();
}