package com.eq2.parchis.cliente.modelo;

import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;
import com.eq2.parchis.comunes.eventos.Evento;

/**
 * Contrato para los observadores del modelo cliente.
 */
public interface IObservador {

    void actualizar(TipoActualizacionModelo tipoActualizacionModelo);
}