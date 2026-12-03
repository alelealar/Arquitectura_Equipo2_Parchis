package com.eq2.parchis.cliente.eventos;

import com.eq2.parchis.cliente.control.IControlPartida;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.bus.ISubscriptor;

import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.DadoLanzadoEvento;
import com.eq2.parchis.comunes.eventos.TurnoCambiadoEvento;
import com.eq2.parchis.comunes.eventos.PenalizacionEvento;
import com.eq2.parchis.comunes.eventos.LanzamientoRechazadoEvento;

import java.util.Objects;

/**
 * Recibe los eventos provenientes del servidor
 * y los canaliza hacia el controlador correspondiente.
 */
public class ManejadorEventosCliente implements ISubscriptor {

    private final IControlPartida controlador;
    private final IBusEventos busEventos;

    public ManejadorEventosCliente(IControlPartida controlador, IBusEventos busEventos) {
        this.controlador = Objects.requireNonNull(controlador);
        this.busEventos = Objects.requireNonNull(busEventos);
        suscribirEventos();
    }

    /**
     * Suscribe el manejador a los eventos del servidor.
     */
    private void suscribirEventos() {
        busEventos.suscribir(DadoLanzadoEvento.class, this);
        busEventos.suscribir(TurnoCambiadoEvento.class, this);
        busEventos.suscribir(PenalizacionEvento.class, this);
        busEventos.suscribir(LanzamientoRechazadoEvento.class, this);
    }

    /**
     * Identifica el tipo de evento recibido
     * y ejecuta su procesamiento correspondiente.
     */
    @Override
    public void manejar(Evento evento) {
        switch (evento) {
            case DadoLanzadoEvento dadoLanzado -> procesarDadoLanzado(dadoLanzado);
            case TurnoCambiadoEvento turnoCambiado -> procesarTurnoCambiado(turnoCambiado);
            case PenalizacionEvento penalizacion -> procesarPenalizacion(penalizacion);
            case LanzamientoRechazadoEvento rechazo -> procesarLanzamientoRechazado(rechazo);
            default -> {
                // Evento no atendido por el manejador.
            }
        }
    }

    /**
     * Procesa el resultado del lanzamiento del dado.
     */
    private void procesarDadoLanzado(DadoLanzadoEvento evento) {
        controlador.procesarDadoLanzado(evento.getDto());
    }

    /**
     * Procesa el cambio de turno.
     */
    private void procesarTurnoCambiado(TurnoCambiadoEvento evento) {
        controlador.procesarTurnoCambiado(evento.getDto());
    }

    /**
     * Procesa una penalización aplicada al jugador.
     */
    private void procesarPenalizacion(PenalizacionEvento evento) {
        controlador.procesarPenalizacion(evento.getDto());
    }

    /**
     * Procesa el rechazo de una solicitud de lanzamiento.
     */
    private void procesarLanzamientoRechazado(LanzamientoRechazadoEvento evento) {
        controlador.procesarLanzamientoRechazado(evento.getDto());
    }
}