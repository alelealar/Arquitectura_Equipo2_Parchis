package com.eq2.parchis.servidor.eventos;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.bus.ISubscriptor;

import com.eq2.parchis.comunes.dtos.*;
import com.eq2.parchis.comunes.eventos.*;

import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoIncorporacion;
import com.eq2.parchis.servidor.mediador.IMediadorServidor;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoLanzamiento;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoConexion;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoInicio;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoMovimiento;

import com.eq2.parchis.servidor.red.RegistroConexiones;
import com.eq2.parchis.servidor.red.ConexionCerradaEvento;

import java.util.Objects;

/**
 * Recibe las solicitudes de los clientes,
 * invoca las operaciones del mediador
 * y publica los resultados en el bus.
 */
public class ManejadorEventosServidor implements ISubscriptor {

    private final IBusEventos bus;
    private final IMediadorServidor mediador;
    private final RegistroConexiones registroConexiones;

    public ManejadorEventosServidor(IBusEventos bus, IMediadorServidor mediador, RegistroConexiones registroConexiones) {
        this.bus = Objects.requireNonNull(bus);
        this.mediador = Objects.requireNonNull(mediador);
        this.registroConexiones = Objects.requireNonNull(registroConexiones);
        suscribirEventos();
        suscribirEventosFichas();
    }

    private void suscribirEventosFichas() {
        bus.suscribir(SolicitarMoverFichaEvento.class, this);
        bus.suscribir(SolicitarIncorporarFichaEvento.class, this);
    }

    private void suscribirEventos() {
        bus.suscribir(SolicitarLanzarDadoEvento.class, this);
        bus.suscribir(ConexionCerradaEvento.class, this);
        bus.suscribir(ConectarEvento.class, this);
        bus.suscribir(ResponderSolicitudEvento.class, this);
        bus.suscribir(IniciarPartidaEvento.class, this);
        bus.suscribir(ConfigurarPartidaEvento.class, this);
        bus.suscribir(SolicitarConfigurarUsuarioEvento.class, this);
        bus.suscribir(ConfirmarInicioCommand.class, this);
    }

    @Override
    public synchronized void manejar(Evento evento) {
        switch (evento) {
            case SolicitarLanzarDadoEvento solicitud -> procesarLanzarDado(solicitud);
            case ConexionCerradaEvento conexionCerrada -> procesarConexionCerrada(conexionCerrada);
            case ConectarEvento conectar -> procesarConectar(conectar);
            case ResponderSolicitudEvento respuesta -> procesarResponder(respuesta);
            case IniciarPartidaEvento iniciar -> procesarIniciar(iniciar);
            case ConfigurarPartidaEvento configurar -> procesarConfigurarPartida(configurar);
            case SolicitarMoverFichaEvento mover -> procesarMoverFicha(mover);
            case SolicitarIncorporarFichaEvento e -> procesarIncorporarFicha(e);
            case SolicitarConfigurarUsuarioEvento configurarUsuario -> procesarConfigurarUsuario(configurarUsuario);
            case ConfirmarInicioCommand confirmarInicio -> procesarConfirmarInicio(confirmarInicio);
            default -> {
            }
        }
    }

    private void procesarConfigurarUsuario(SolicitarConfigurarUsuarioEvento evento) {
        Long idConexion = evento.getIdConexionOrigen();
        if (idConexion == null) {
            return;
        }
        Long idJugador = registroConexiones.obtenerIdJugador(idConexion);
        SolicitudConfigurarUsuarioDTO solicitud = evento.getDto();
        UsuarioConfiguradoDTO resultado;
        try {
            if (idJugador == null) {
                throw new IllegalStateException("La conexión no tiene un jugador registrado.");
            }
            resultado = mediador.configurarUsuario(solicitud, idJugador);
        } catch (IllegalArgumentException | IllegalStateException e) {
            publicarConfiguracionUsuarioRechazada(
                    idConexion,
                    solicitud,
                    e.getMessage()
            );
            return;
        }
        bus.publicar(new UsuarioConfiguradoEvento(resultado));
    }

    private void publicarConfiguracionUsuarioRechazada(Long idConexion, SolicitudConfigurarUsuarioDTO solicitud, String motivo) {
        Long idPartida = solicitud != null ? solicitud.getIdPartida() : null;
        ConfiguracionUsuarioRechazadaDTO dto = new ConfiguracionUsuarioRechazadaDTO(idPartida, motivo);
        bus.publicar(new ConfigurarUsuarioRechazadoEvento(dto, idConexion));
    }

    private void procesarLanzarDado(SolicitarLanzarDadoEvento evento) {
        Long idConexion = evento.getIdConexionOrigen();
        SolicitudLanzarDadoDTO solicitud = evento.getDto();
        Long idPartida = solicitud != null ? solicitud.getIdPartida() : null;

        if (idConexion == null) {
            return;
        }
        Long idJugador = registroConexiones.obtenerIdJugador(idConexion);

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
            resultado = mediador.lanzarDado(solicitud, idJugador);
        } catch (IllegalArgumentException | IllegalStateException e) {
            publicarRechazo(
                    idConexion,
                    idPartida,
                    e.getMessage()
            );
            return;
        }

        bus.publicar(new DadoLanzadoEvento(resultado.getDadoLanzado()));

        if (resultado.huboPenalizacion()) {
            bus.publicar(new PenalizacionEvento(resultado.getPenalizacion()));
        }

        if (resultado.huboCambioTurno()) {
            bus.publicar(new TurnoCambiadoEvento(resultado.getTurnoCambiado()));
        }
    }

    private void procesarMoverFicha(SolicitarMoverFichaEvento evento) {
        Long idConexion = evento.getIdConexionOrigen();
        if (idConexion == null) {
            return;
        }
        Long idJugador = registroConexiones.obtenerIdJugador(idConexion);
        ResultadoMovimiento resultado;
        try {
            if (idJugador == null) {
                throw new IllegalStateException("La conexión no tiene un jugador registrado.");
            }
            resultado = mediador.moverFicha(evento.getDto(), idJugador);
        } catch (IllegalArgumentException | IllegalStateException e) {
            publicarMovimientoRechazado(idConexion, evento.getDto(), e.getMessage());
            return;
        }
        bus.publicar(new FichaMovidaEvento(resultado.getFichaMovida()));
        if (resultado.huboCambioTurno()) {
            bus.publicar(new TurnoCambiadoEvento(resultado.getTurnoCambiado()));
        }
        if (resultado.partidaFinalizada()) {
            bus.publicar(new PartidaFinalizadaEvento(resultado.getPartidaFinalizada()));
        }
    }

    private void publicarMovimientoRechazado(Long idConexion, SolicitudMoverFichaDTO solicitud, String motivo) {
        Long idPartida = solicitud != null ? solicitud.getIdPartida() : null;
        Long idFicha = solicitud != null ? solicitud.getIdFicha() : null;
        bus.publicar(new MovimientoRechazadoEvento(
                new MovimientoRechazadoDTO(idPartida, idFicha, motivo), idConexion));
    }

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

    private void procesarConexionCerrada(ConexionCerradaEvento evento) {
        registroConexiones.eliminarConexion(evento.getIdConexionOrigen());
    }

    private void procesarConectar(ConectarEvento evento) {
        Long idConexion = evento.getIdConexionOrigen();
        if (idConexion == null || evento.getDto() == null) {
            return;
        }
        ResultadoConexion resultado;
        try {
            resultado = mediador.conectarJugador(idConexion, evento.getDto().getNombre());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Sala: conexión " + idConexion + " no admitida: " + e.getMessage());
            return;
        }
        publicarResultadoConexion(resultado);
    }

    private void procesarResponder(ResponderSolicitudEvento evento) {
        Long idConexion = evento.getIdConexionOrigen();
        if (idConexion == null || evento.getDto() == null || evento.getDto().getIdSolicitud() == null) {
            return;
        }
        ResultadoConexion resultado;
        try {
            resultado = mediador.responderSolicitud(idConexion, evento.getDto().getIdSolicitud(),
                    evento.getDto().isAceptada());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println("Sala: respuesta de la conexión " + idConexion + " ignorada: " + e.getMessage());
            return;
        }
        publicarResultadoConexion(resultado);
    }

    private void procesarIniciar(IniciarPartidaEvento evento) {
        Long idConexion = evento.getIdConexionOrigen();
        if (idConexion == null) {
            return;
        }
        ResultadoInicio resultado;
        try {
            resultado = mediador.iniciarPartida(idConexion);
        } catch (IllegalArgumentException | IllegalStateException e) {
            bus.publicar(new InicioRechazadoEvento(e.getMessage(), idConexion));
            return;
        }
        for (Long conexion : resultado.getConexionesJugadores()) {
            bus.publicar(new PartidaIniciadaEvento(resultado.getPartida(), conexion));
        }
    }

    private void procesarConfigurarPartida(ConfigurarPartidaEvento evento) {
        Long idConexion = evento.getIdConexionOrigen();
        if (idConexion == null) {
            return;
        }
        try {
            var conexiones = mediador.configurarPartida(idConexion, evento.getIdPartida(), evento.getDto());
            for (Long conexion : conexiones) {
                bus.publicar(new PartidaConfiguradaEvento(evento.getIdPartida(), evento.getDto(), conexion));
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            bus.publicar(new ConfiguracionRechazadaEvento(e.getMessage(), idConexion));
        }
    }

    private void publicarResultadoConexion(ResultadoConexion resultado) {
        switch (resultado.getTipo()) {
            case ADMITIDO -> publicarIngreso(resultado);
            case PENDIENTE -> bus.publicar(new SolicitudAnfitrionEvento(
                    resultado.getSolicitud(), resultado.getIdConexionAnfitrion()));
            case RECHAZADO -> {
            }
        }
    }

    private void publicarIngreso(ResultadoConexion resultado) {
        Long idConexion = resultado.getIdConexionSolicitante();
        registroConexiones.registrarJugador(idConexion, resultado.getJugador().getIdJugador());
        bus.publicar(new IngresoConfirmadoEvento(resultado.getSala(), idConexion));
        for (Long otra : resultado.getConexionesEnSala()) {
            bus.publicar(new JugadorUnidoEvento(resultado.getJugador(), otra));
        }
        publicarInicioAutomaticoSiAplica();
    }

    private void publicarInicioAutomaticoSiAplica() {
        ResultadoInicio inicioAutomatico = mediador.consumirInicioAutomatico();
        if (inicioAutomatico != null) {
            for (Long conexion : inicioAutomatico.getConexionesJugadores()) {
                bus.publicar(new PartidaIniciadaEvento(inicioAutomatico.getPartida(), conexion));
            }
        }
    }

    private void procesarIncorporarFicha(SolicitarIncorporarFichaEvento evento) {
        Long idConexion = evento.getIdConexionOrigen();
        if (idConexion == null) {
            return;
        }
        SolicitudIncorporarFichaDTO solicitud = evento.getDto();
        Long idPartida = solicitud != null ? solicitud.getIdPartida() : null;
        Long idFicha = solicitud != null ? solicitud.getIdFicha() : null;
        Long idJugador = registroConexiones.obtenerIdJugador(idConexion);
        if (idJugador == null) {
            publicarIncorporacionRechazada(
                    idConexion,
                    idPartida,
                    idFicha,
                    "La conexión no tiene un jugador asociado."
            );
            return;
        }
        try {
            ResultadoIncorporacion resultado = mediador.incorporarFicha(solicitud, idJugador);
            bus.publicar(new FichaIncorporadaEvento(resultado.getFichaIncorporada()));
            if (resultado.huboCambioTurno()) {
                bus.publicar(new TurnoCambiadoEvento(resultado.getTurnoCambiado()));
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            publicarIncorporacionRechazada(
                    idConexion,
                    idPartida,
                    idFicha,
                    e.getMessage()
            );
        }
    }

    private void procesarConfirmarInicio(ConfirmarInicioCommand evento) {
        Long idConexion = evento.getIdConexionOrigen();
        Long idJugador = evento.getIdJugador();
        if (idJugador == null && idConexion != null) {
            idJugador = registroConexiones.obtenerIdJugador(idConexion);
        }
        if (idJugador == null) {
            return;
        }
        bus.publicar(new JugadorListoEvent(evento.getIdPartida(), idJugador, evento.isListo()));
    }

    private void publicarIncorporacionRechazada(Long idConexion, Long idPartida, Long idFicha, String motivo) {
        IncorporacionRechazadaDTO dto =
                new IncorporacionRechazadaDTO(
                        idPartida,
                        idFicha,
                        motivo
                );
        bus.publicar(new IncorporacionRechazadaEvento(dto, idConexion));
    }
}