package com.eq2.parchis.cliente.modelo;

import com.eq2.parchis.comunes.dtos.*;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;
import com.eq2.parchis.comunes.eventos.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Almacena el estado local del cliente y notifica
 * a los observadores cuando recibe actualizaciones.
 */
public class ModeloCliente implements IModeloCliente {

    private final List<IObservador> observadores = new CopyOnWriteArrayList<>();
    private final Long idPartida;
    private final Long idJugadorLocal;
    private Long idJugadorActual;
    private Long idJugadorUltimoLanzamiento;
    private int resultadoDado;
    private List<FichaDTO> fichasMovibles;
    private PenalizacionDTO ultimaPenalizacion;
    private String ultimoError;

    // H3: estado de la sala
    private String nombreJugador;
    private EstadoConexion estadoConexion = EstadoConexion.DESCONECTADO;
    private JugadorDTO jugadorLocal;
    private JugadorDTO anfitrion;
    private final List<JugadorDTO> jugadores = new ArrayList<>();
    private final List<SolicitudEntrante> solicitudesEntrantes = new ArrayList<>();

    public ModeloCliente(Long idPartida, Long idJugadorLocal, Long idJugadorActual) {
        this.idPartida = Objects.requireNonNull(idPartida);
        this.idJugadorLocal = Objects.requireNonNull(idJugadorLocal);
        this.idJugadorActual = idJugadorActual;
        this.resultadoDado = 0;
        this.fichasMovibles = List.of();
        this.ultimaPenalizacion = null;
        this.ultimoError = null;
    }

    // H3: el cliente aún no conoce la partida ni su id; llegan al ser admitido.
    public ModeloCliente() {
        this.idPartida = null;
        this.idJugadorLocal = null;
        this.fichasMovibles = List.of();
    }

    @Override
    public void agregarObserver(IObservador observer) {
        if (observer != null && !observadores.contains(observer)) {
            observadores.add(observer);
        }
    }

    @Override
    public void eliminarObserver(IObservador observer) {
        observadores.remove(observer);
    }

    private void notificarObservers(TipoActualizacionModelo tipoActualizacionModelo) {
        for (IObservador observer : observadores) {
            observer.actualizar(tipoActualizacionModelo);
        }
    }

    @Override
    public void actualizarDado(DadoLanzadoDTO dto) {
        if (!Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        resultadoDado = dto.getResultadoDado();
        idJugadorUltimoLanzamiento = dto.getIdJugador();
        fichasMovibles = List.copyOf(dto.getFichasMovibles());
        ultimaPenalizacion = null;
        ultimoError = null;
        notificarObservers(TipoActualizacionModelo.DADO_LANZADO);
    }

    @Override
    public void actualizarTurno(TurnoCambiadoDTO dto) {
        if (!Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        idJugadorActual = dto.getIdJugadorActual();
        fichasMovibles = List.of();
        ultimoError = null;
        notificarObservers(TipoActualizacionModelo.TURNO_CAMBIADO);
    }

    @Override
    public void aplicarPenalizacion(PenalizacionDTO dto) {
        if (!Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        ultimaPenalizacion = dto;
        fichasMovibles = List.of();
        notificarObservers(TipoActualizacionModelo.PENALIZACION);
    }

    @Override
    public void registrarRechazo(LanzamientoRechazadoDTO dto) {
        if (dto.getIdPartida() != null && !Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        ultimoError = dto.getMotivo();
        notificarObservers(TipoActualizacionModelo.LANZAMIENTO_RECHAZADO);
    }

    @Override
    public boolean esMiTurno() {
        return Objects.equals(
                idJugadorLocal,
                idJugadorActual
        );
    }

    @Override
    public boolean puedeLanzarDado() {
        return esMiTurno() && fichasMovibles.isEmpty() && ultimaPenalizacion == null;
    }

    @Override
    public Long getIdPartida() {return idPartida;}

    @Override
    public Long getIdJugadorLocal() {return idJugadorLocal;}

    @Override
    public Long getIdJugadorActual() {return idJugadorActual;}

    @Override
    public Long getIdJugadorUltimoLanzamiento() {return idJugadorUltimoLanzamiento;}

    @Override
    public int getResultadoDado() {return resultadoDado;}

    @Override
    public List<FichaDTO> getFichasMovibles() {return fichasMovibles;}

    @Override
    public PenalizacionDTO getUltimaPenalizacion() {return ultimaPenalizacion;}

    @Override
    public String getUltimoError() {return ultimoError;}

    // H3
    @Override
    public void setNombreJugador(String nombre) {
        this.nombreJugador = nombre;
    }

    // H3
    @Override
    public void setEstadoConexion(EstadoConexion estado) {
        this.estadoConexion = Objects.requireNonNull(estado);
        notificarObservers(TipoActualizacionModelo.ESTADO_CONEXION);
    }

    // H3
    @Override
    public void actualizarSala(SalaDTO sala) {
        jugadorLocal = sala.getJugadorLocal();
        anfitrion = sala.getAnfitrion();
        jugadores.clear();
        jugadores.addAll(sala.getJugadores());
        estadoConexion = EstadoConexion.EN_SALA;
        notificarObservers(TipoActualizacionModelo.SALA_ACTUALIZADA);
    }

    // H3
    @Override
    public void agregarJugador(JugadorDTO jugador) {
        if (jugador != null && !jugadores.contains(jugador)) {
            jugadores.add(jugador);
            notificarObservers(TipoActualizacionModelo.SALA_ACTUALIZADA);
        }
    }

    // H3
    @Override
    public void agregarSolicitud(SolicitudEntrante solicitud) {
        solicitudesEntrantes.add(Objects.requireNonNull(solicitud));
        notificarObservers(TipoActualizacionModelo.SOLICITUDES_ACTUALIZADAS);
    }

    // H3
    @Override
    public void quitarSolicitud(long idSolicitud) {
        if (solicitudesEntrantes.removeIf(s -> s.getIdSolicitud() == idSolicitud)) {
            notificarObservers(TipoActualizacionModelo.SOLICITUDES_ACTUALIZADAS);
        }
    }

    // H3
    @Override
    public String getNombreJugador() {return nombreJugador;}

    // H3
    @Override
    public EstadoConexion getEstadoConexion() {return estadoConexion;}

    // H3
    @Override
    public JugadorDTO getJugadorLocal() {return jugadorLocal;}

    // H3
    @Override
    public JugadorDTO getAnfitrion() {return anfitrion;}

    // H3
    @Override
    public List<JugadorDTO> getJugadores() {return List.copyOf(jugadores);}

    // H3
    @Override
    public List<SolicitudEntrante> getSolicitudesEntrantes() {return List.copyOf(solicitudesEntrantes);}

    // H3
    @Override
    public boolean esAnfitrion() {
        return jugadorLocal != null && jugadorLocal.equals(anfitrion);
    }
}