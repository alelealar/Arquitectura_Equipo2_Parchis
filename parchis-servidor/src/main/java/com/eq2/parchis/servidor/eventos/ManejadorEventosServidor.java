package com.eq2.parchis.servidor.eventos;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.bus.ISubscriptor;

import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.SolicitarLanzarDadoEvento;
import com.eq2.parchis.comunes.eventos.DadoLanzadoEvento;
import com.eq2.parchis.comunes.eventos.PenalizacionEvento;
import com.eq2.parchis.comunes.eventos.TurnoCambiadoEvento;
import com.eq2.parchis.comunes.eventos.LanzamientoRechazadoEvento;

import com.eq2.parchis.comunes.dtos.SolicitudLanzarDadoDTO;
import com.eq2.parchis.comunes.dtos.LanzamientoRechazadoDTO;

import com.eq2.parchis.servidor.mediador.IMediadorServidor;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoLanzamiento;

import com.eq2.parchis.servidor.red.RegistroConexiones;
import com.eq2.parchis.servidor.red.ConexionCerradaEvento;

import java.util.Objects;

/**
 * Recibe las solicitudes de los clientes,
 * invoca las operaciones de la fachada
 * y publica los resultados en el bus.
 */
public class ManejadorEventosServidor implements ISubscriptor {

    private final IBusEventos bus;
    private final IMediadorServidor fachada;
    private final RegistroConexiones registroConexiones;

    public ManejadorEventosServidor(IBusEventos bus, IMediadorServidor fachada, RegistroConexiones registroConexiones) {
        this.bus = Objects.requireNonNull(bus);
        this.fachada = Objects.requireNonNull(fachada);
        this.registroConexiones = Objects.requireNonNull(registroConexiones);
        suscribirEventos();
    }

    /**
     * Registra los eventos que atenderá el manejador.
     */
    private void suscribirEventos() {
        bus.suscribir(SolicitarLanzarDadoEvento.class, this);
        bus.suscribir(ConexionCerradaEvento.class, this);
    }

    /**
     * Recibe y distribuye los eventos según su tipo.
     */
    @Override
    public synchronized void manejar(Evento evento) {
        switch (evento) {
            case SolicitarLanzarDadoEvento solicitud -> procesarLanzarDado(solicitud);
            case ConexionCerradaEvento conexionCerrada -> procesarConexionCerrada(conexionCerrada);
            default -> {
                // Evento no atendido por este manejador.
            }
        }
    }

    /**
     * Procesa la solicitud de lanzamiento del dado.
     */
    private void procesarLanzarDado(SolicitarLanzarDadoEvento evento) {
        Long idConexion = evento.getIdConexionOrigen();
        SolicitudLanzarDadoDTO solicitud = evento.getDto();
        Long idPartida = solicitud != null ? solicitud.getIdPartida() : null;

        // Una solicitud de red debe tener un origen.
        if (idConexion == null) {
            return;
        }
        Long idJugador = registroConexiones.obtenerIdJugador(idConexion);

        // Verificar que la conexión tenga un jugador asociado.
        if (idJugador == null) {
            publicarRechazo(
                    idConexion,
                    idPartida,
                    "La conexión no tiene un jugador registrado."
            );
            return;
        }

        ResultadoLanzamiento resultado;
        try {
            // Ejecutar la operación mediante la fachada.
            resultado = fachada.lanzarDado(solicitud, idJugador);
        } catch (IllegalArgumentException | IllegalStateException e) {
            publicarRechazo(
                    idConexion,
                    idPartida,
                    e.getMessage()
            );
            return;
        }

        // Publicar el resultado del lanzamiento.
        bus.publicar(new DadoLanzadoEvento(resultado.getDadoLanzado()));

        // Publicar la penalización, si ocurrió.
        if (resultado.huboPenalizacion()) {
            bus.publicar(new PenalizacionEvento(resultado.getPenalizacion()));
        }

        // Publicar el cambio de turno, si ocurrió.
        if (resultado.huboCambioTurno()) {
            bus.publicar(new TurnoCambiadoEvento(resultado.getTurnoCambiado()));
        }
    }

    /**
     * Notifica un rechazo exclusivamente
     * al cliente que realizó la solicitud.
     */
    private void publicarRechazo(Long idConexion, Long idPartida, String motivo) {
        LanzamientoRechazadoDTO dto =
                new LanzamientoRechazadoDTO(
                        idPartida,
                        motivo
                );
        LanzamientoRechazadoEvento evento =
                new LanzamientoRechazadoEvento(
                        dto,
                        idConexion
                );
        bus.publicar(evento);
    }

    /**
     * Elimina la asociación cuando un cliente
     * se desconecta del servidor.
     */
    private void procesarConexionCerrada(ConexionCerradaEvento evento) {
        registroConexiones.eliminarConexion(evento.getIdConexionOrigen());
    }
}