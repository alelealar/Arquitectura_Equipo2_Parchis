package com.eq2.parchis.cliente.control;

import com.eq2.parchis.cliente.modelo.IModeloCliente;

import com.eq2.parchis.comunes.bus.IBusEventos;

import com.eq2.parchis.comunes.dtos.*;
import com.eq2.parchis.comunes.eventos.SolicitarIncorporarFichaEvento;
import com.eq2.parchis.comunes.eventos.SolicitarMoverFichaEvento;

import com.eq2.parchis.comunes.eventos.SolicitarLanzarDadoEvento;

import com.eq2.parchis.comunes.eventos.PartidaFinalizadaEvento;

import javax.swing.SwingUtilities;
import java.util.Objects;

/**
 * Controlador encargado de comunicar las acciones
 * de la vista y las respuestas del servidor
 * con el modelo del cliente.
 */
public class ControlPartida implements IControlPartida {

    private final IModeloCliente modelo;
    private final IBusEventos bus;

    public ControlPartida(IModeloCliente modelo, IBusEventos bus) {
        this.modelo = Objects.requireNonNull(modelo);
        this.bus = Objects.requireNonNull(bus);
    }

    @Override
    public void solicitarLanzarDado() {
        SolicitudLanzarDadoDTO dto = new SolicitudLanzarDadoDTO(modelo.getIdPartida());
        SolicitarLanzarDadoEvento evento = new SolicitarLanzarDadoEvento(dto);
        bus.publicar(evento);
    }

    @Override
    public void procesarDadoLanzado(DadoLanzadoDTO dto) {
        ejecutarEnEDT(() -> modelo.actualizarDado(dto));
    }

    @Override
    public void procesarTurnoCambiado(TurnoCambiadoDTO dto) {
        ejecutarEnEDT(() -> modelo.actualizarTurno(dto));
    }

    @Override
    public void procesarPenalizacion(PenalizacionDTO dto) {
        ejecutarEnEDT(() -> modelo.aplicarPenalizacion(dto));
    }

    @Override
    public void procesarLanzamientoRechazado(LanzamientoRechazadoDTO dto) {
        ejecutarEnEDT(() -> modelo.registrarRechazo(dto));
    }

    // Pide al servidor mover la ficha elegida con el movimiento pendiente.
    @Override
    public void solicitarMoverFicha(Long idFicha) {
        bus.publicar(new SolicitarMoverFichaEvento(new SolicitudMoverFichaDTO(modelo.getIdPartida(), idFicha)));
    }

    @Override
    public void procesarFichaMovida(FichaMovidaDTO dto) {
        ejecutarEnEDT(() -> modelo.actualizarFichas(dto));
    }

    @Override
    public void procesarMovimientoRechazado(MovimientoRechazadoDTO dto) {
        ejecutarEnEDT(() -> modelo.registrarMovimientoRechazado(dto));
    }

    @Override
    public void solicitarIncorporarFicha(Long idFicha) {
        SolicitudIncorporarFichaDTO dto = new SolicitudIncorporarFichaDTO(modelo.getIdPartida(), idFicha);
        bus.publicar(new SolicitarIncorporarFichaEvento(dto));
    }

    @Override
    public void procesarFichaIncorporada(FichaIncorporadaDTO dto) {
        ejecutarEnEDT(() -> modelo.actualizarFichaIncorporada(dto));
    }

    @Override
    public void procesarIncorporacionRechazada(IncorporacionRechazadaDTO dto) {
        ejecutarEnEDT(() -> modelo.registrarIncorporacionRechazada(dto));
    }

    @Override
    public void procesarPartidaFinalizada(PartidaFinalizadaDTO dto) {
        ejecutarEnEDT(() -> modelo.finalizarPartida(dto));
    }

    /**
     * Ejecuta las actualizaciones del modelo
     * en el hilo de eventos de Swing.
     */
    private void ejecutarEnEDT(Runnable accion) {
        if (SwingUtilities.isEventDispatchThread()) {
            accion.run();
        } else {
            SwingUtilities.invokeLater(accion);
        }
    }
}
