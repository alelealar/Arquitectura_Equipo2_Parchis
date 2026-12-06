package com.eq2.parchis.cliente.eventos;

import com.eq2.parchis.cliente.control.IControlPartida;
import com.eq2.parchis.cliente.control.IControlConexion;
import com.eq2.parchis.cliente.control.IControlConfigurarUsuario;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.bus.ISubscriptor;

import com.eq2.parchis.comunes.eventos.*;

import java.util.Objects;

/**
 * Recibe los eventos provenientes del servidor
 * y los canaliza hacia el controlador correspondiente.
 */
public class ManejadorEventosCliente implements ISubscriptor {

    private final IControlPartida controlador;
    private IControlConfigurarUsuario controlConfiguracionUsuario;
    private final IBusEventos busEventos;

    // Es null en el arranque de prueba sin sala (ClientePruebaDado).
    private IControlConexion controlConexion;

    public ManejadorEventosCliente(IControlPartida controlador, IBusEventos busEventos) {
        this.controlador = Objects.requireNonNull(controlador);
        this.busEventos = Objects.requireNonNull(busEventos);
        suscribirEventos();
        suscribirEventosFichas();
    }

    public ManejadorEventosCliente(IControlPartida controlador, IControlConexion controlConexion, IControlConfigurarUsuario controlConfiguracionUsuario, IBusEventos busEventos) {
        this(controlador, controlConexion, busEventos);
        this.controlConfiguracionUsuario = Objects.requireNonNull(controlConfiguracionUsuario);
        suscribirEventosConfiguracionUsuario();
    }

    //Eventos de la configuracion del usuario
    private void suscribirEventosConfiguracionUsuario() {
        busEventos.suscribir(UsuarioConfiguradoEvento.class, this);
        busEventos.suscribir(ConfigurarUsuarioRechazadoEvento.class, this);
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
        busEventos.suscribir(PartidaConfiguradaEvento.class, this);
        busEventos.suscribir(ConfiguracionRechazadaEvento.class, this);
        busEventos.suscribir(FalloConexionEvento.class, this);
    }

    /**
     * Suscribe el manejador a los eventos del servidor.
     */
    private void suscribirEventos() {
        busEventos.suscribir(DadoLanzadoEvento.class, this);
        busEventos.suscribir(TurnoCambiadoEvento.class, this);
        busEventos.suscribir(PenalizacionEvento.class, this);
        busEventos.suscribir(LanzamientoRechazadoEvento.class, this);
        busEventos.suscribir(PartidaFinalizadaEvento.class, this);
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
            case PartidaConfiguradaEvento configurada ->
                    controlConexion.partidaConfigurada(configurada.getIdPartida(), configurada.getDto());
            case ConfiguracionRechazadaEvento rechazo -> controlConexion.configuracionRechazada(rechazo.getMotivo());
            case FalloConexionEvento fallo -> controlConexion.falloConexion(fallo.getMensaje());
            case PartidaIniciadaEvento iniciada -> controlConexion.partidaIniciada(iniciada.getDto());
            case InicioRechazadoEvento rechazo -> controlConexion.inicioRechazado(rechazo.getMotivo());
            case PartidaFinalizadaEvento finalizada -> controlador.procesarPartidaFinalizada(finalizada.getDto());
            case UsuarioConfiguradoEvento configurado -> controlConfiguracionUsuario.procesarUsuarioConfigurado(configurado.getDto());
            case ConfigurarUsuarioRechazadoEvento rechazo -> controlConfiguracionUsuario.procesarConfiguracionUsuarioRechazada(rechazo.getDto());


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
