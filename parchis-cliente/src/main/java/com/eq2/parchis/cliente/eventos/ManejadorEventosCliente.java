package com.eq2.parchis.cliente.eventos;

import com.eq2.parchis.cliente.control.IControlPartida;
import com.eq2.parchis.cliente.control.IControlConexion;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.bus.ISubscriptor;

import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.DadoLanzadoEvento;
import com.eq2.parchis.comunes.eventos.TurnoCambiadoEvento;
import com.eq2.parchis.comunes.eventos.PenalizacionEvento;
import com.eq2.parchis.comunes.eventos.LanzamientoRechazadoEvento;
import com.eq2.parchis.comunes.eventos.IngresoConfirmadoEvento;
import com.eq2.parchis.comunes.eventos.SolicitudAnfitrionEvento;
import com.eq2.parchis.comunes.eventos.JugadorUnidoEvento;
import com.eq2.parchis.comunes.eventos.PartidaIniciadaEvento;
import com.eq2.parchis.comunes.eventos.InicioRechazadoEvento;
import com.eq2.parchis.comunes.eventos.FichaMovidaEvento;
import com.eq2.parchis.comunes.eventos.MovimientoRechazadoEvento;
import com.eq2.parchis.comunes.eventos.FichaIncorporadaEvento;
import com.eq2.parchis.comunes.eventos.IncorporacionRechazadaEvento;

import java.util.Objects;

/**
 * Recibe los eventos provenientes del servidor
 * y los canaliza hacia el controlador correspondiente.
 */
public class ManejadorEventosCliente implements ISubscriptor {

    private final IControlPartida controlador;
    private final IBusEventos busEventos;

    // Es null en el arranque de prueba sin sala (ClientePruebaDado).
    private IControlConexion controlConexion;

    public ManejadorEventosCliente(IControlPartida controlador, IBusEventos busEventos) {
        this.controlador = Objects.requireNonNull(controlador);
        this.busEventos = Objects.requireNonNull(busEventos);
        suscribirEventos();
        suscribirEventosFichas();
    }

    // Eventos del movimiento de fichas.
    private void suscribirEventosFichas() {
        busEventos.suscribir(FichaMovidaEvento.class, this);
        busEventos.suscribir(MovimientoRechazadoEvento.class, this);
        busEventos.suscribir(FichaIncorporadaEvento.class, this);
        busEventos.suscribir(IncorporacionRechazadaEvento.class, this);
    }

    // Constructor del modo sala; además atiende los eventos de la sala.
    public ManejadorEventosCliente(IControlPartida controlador, IControlConexion controlConexion,
                                   IBusEventos busEventos) {
        this(controlador, busEventos);
        this.controlConexion = Objects.requireNonNull(controlConexion);
        suscribirEventosSala();
    }

    // Eventos de la sala que atiende ControlConexion.
    private void suscribirEventosSala() {
        busEventos.suscribir(IngresoConfirmadoEvento.class, this);
        busEventos.suscribir(SolicitudAnfitrionEvento.class, this);
        busEventos.suscribir(JugadorUnidoEvento.class, this);
        busEventos.suscribir(PartidaIniciadaEvento.class, this);
        busEventos.suscribir(InicioRechazadoEvento.class, this);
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
            case FichaMovidaEvento movida -> controlador.procesarFichaMovida(movida.getDto());
            case MovimientoRechazadoEvento rechazo -> controlador.procesarMovimientoRechazado(rechazo.getDto());
            case FichaIncorporadaEvento incorporada -> controlador.procesarFichaIncorporada(incorporada.getDto());
            case IncorporacionRechazadaEvento rechazo -> controlador.procesarIncorporacionRechazada(rechazo.getDto());
            // Eventos de la sala.
            case IngresoConfirmadoEvento ingreso -> controlConexion.ingresoConfirmado(ingreso.getDto());
            case SolicitudAnfitrionEvento solicitud -> controlConexion.solicitudRecibida(solicitud.getDto());
            case JugadorUnidoEvento unido -> controlConexion.jugadorUnido(unido.getDto());
            case PartidaIniciadaEvento iniciada -> controlConexion.partidaIniciada(iniciada.getDto());
            case InicioRechazadoEvento rechazo -> controlConexion.inicioRechazado(rechazo.getMotivo());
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