package com.eq2.parchis.cliente.modelo;

import com.eq2.parchis.comunes.dtos.*;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class ModeloCliente implements IModeloCliente {

    private final List<IObservador> observadores = new CopyOnWriteArrayList<>();
    private Long idPartida;
    private Long idJugadorLocal;
    private Long idJugadorActual;
    private Long idJugadorUltimoLanzamiento;
    private int resultadoDado;
    private List<FichaDTO> fichasMovibles;
    private PenalizacionDTO ultimaPenalizacion;
    private String ultimoError;

    private String nombreJugador;
    private EstadoConexion estadoConexion = EstadoConexion.DESCONECTADO;
    private JugadorDTO jugadorLocal;
    private JugadorDTO anfitrion;
    private final List<JugadorDTO> jugadores = new ArrayList<>();
    private final List<SolicitudEntrante> solicitudesEntrantes = new ArrayList<>();
    private String mensajeError;
    private ConfiguracionPartidaDTO configuracionPartida =
            new ConfiguracionPartidaDTO("Sala de Parchís", 4, 4, 5);

    private final Map<Long, FichaDTO> fichas = new LinkedHashMap<>();
    private FichaMovidaDTO ultimoMovimiento;
    private FichaIncorporadaDTO ultimaIncorporacion;

    private boolean ultimaCaptura;
    private Long idUltimaFichaCapturada;
    private boolean bonoPendiente;
    private Integer valorBono;
    private boolean bonoPerdido;
    private boolean bonoCapturaPendiente;
    private Integer valorBonoCaptura;
    private boolean bonoCapturaPerdido;

    private UsuarioConfiguradoDTO ultimoUsuarioConfigurado;
    private String errorConfiguracionUsuario;

    private boolean partidaFinalizada;
    private PartidaFinalizadaDTO resultadoFinalPartida;

    private static final int MIN_JUGADORES = 2;

    public ModeloCliente(Long idPartida, Long idJugadorLocal, Long idJugadorActual) {
        this.idPartida = Objects.requireNonNull(idPartida);
        this.idJugadorLocal = Objects.requireNonNull(idJugadorLocal);
        this.idJugadorActual = idJugadorActual;
        this.resultadoDado = 0;
        this.fichasMovibles = List.of();
        this.ultimaPenalizacion = null;
        this.ultimoError = null;
    }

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
        ultimaPenalizacion = null;
        ultimoError = null;
        notificarObservers(TipoActualizacionModelo.TURNO_CAMBIADO);
    }

    @Override
    public void aplicarPenalizacion(PenalizacionDTO dto) {
        if (!Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        ultimaPenalizacion = dto;
        registrarFicha(dto.getFichaPenalizada());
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
        return idJugadorLocal != null && idJugadorActual != null && Objects.equals(idJugadorLocal, idJugadorActual);
    }

    public void finalizarPartida(PartidaFinalizadaDTO dto) {
        if (dto == null || (idPartida != null && !Objects.equals(idPartida, dto.getIdPartida()))) {
            return;
        }
        this.partidaFinalizada = true;
        this.resultadoFinalPartida = dto;
        this.fichasMovibles = List.of();
        notificarObservers(TipoActualizacionModelo.PARTIDA_FINALIZADA);
    }

    public boolean isPartidaFinalizada() {
        return partidaFinalizada;
    }

    public PartidaFinalizadaDTO getResultadoFinalPartida() {
        return resultadoFinalPartida;
    }

    @Override
    public boolean puedeLanzarDado() {
        return !partidaFinalizada && esMiTurno() && fichasMovibles.isEmpty() && ultimaPenalizacion == null;
    }

    @Override
    public Long getIdPartida() { return idPartida; }

    @Override
    public Long getIdJugadorLocal() { return idJugadorLocal; }

    @Override
    public Long getIdJugadorActual() { return idJugadorActual; }

    @Override
    public Long getIdJugadorUltimoLanzamiento() { return idJugadorUltimoLanzamiento; }

    @Override
    public int getResultadoDado() { return resultadoDado; }

    @Override
    public List<FichaDTO> getFichasMovibles() { return fichasMovibles; }

    @Override
    public PenalizacionDTO getUltimaPenalizacion() { return ultimaPenalizacion; }

    @Override
    public String getUltimoError() { return ultimoError; }

    public boolean isUltimaCaptura() {
        return ultimaCaptura;
    }

    public Long getIdUltimaFichaCapturada() {
        return idUltimaFichaCapturada;
    }

    public boolean isBonoPendiente() {
        return bonoPendiente;
    }

    public Integer getValorBono() {
        return valorBono;
    }

    public boolean isBonoPerdido() {
        return bonoPerdido;
    }

    @Override
    public boolean isBonoCapturaPendiente() {
        return bonoCapturaPendiente;
    }

    @Override
    public Integer getValorBonoCaptura() {
        return valorBonoCaptura;
    }

    public boolean isBonoCapturaPerdido() {
        return bonoCapturaPerdido;
    }

    @Override
    public void setNombreJugador(String nombre) {
        this.nombreJugador = nombre;
    }

    @Override
    public void setEstadoConexion(EstadoConexion estado) {
        this.estadoConexion = Objects.requireNonNull(estado);
        notificarObservers(TipoActualizacionModelo.ESTADO_CONEXION);
    }

    @Override
    public void actualizarSala(SalaDTO sala) {
        if (sala == null) {
            return;
        }
        idPartida = sala.getIdPartida();
        if (sala.getJugadorLocal() != null) {
            idJugadorLocal = sala.getJugadorLocal().getIdJugador();
            jugadorLocal = sala.getJugadorLocal();
        }
        mensajeError = null;
        anfitrion = sala.getAnfitrion();
        if (sala.getConfiguracion() != null) {
            configuracionPartida = sala.getConfiguracion();
        }
        jugadores.clear();
        if (sala.getJugadores() != null) {
            jugadores.addAll(sala.getJugadores());
        }
        estadoConexion = EstadoConexion.EN_SALA;
        notificarObservers(TipoActualizacionModelo.SALA_ACTUALIZADA);
    }

    @Override
    public void actualizarConfiguracion(Long idPartida, ConfiguracionPartidaDTO configuracion) {
        if (!Objects.equals(this.idPartida, idPartida) || configuracion == null) {
            return;
        }
        configuracionPartida = configuracion;
        mensajeError = null;
        notificarObservers(TipoActualizacionModelo.CONFIGURACION_ACTUALIZADA);
    }

    @Override
    public void registrarConfiguracionRechazada(String motivo) {
        mensajeError = motivo;
        notificarObservers(TipoActualizacionModelo.CONFIGURACION_RECHAZADA);
    }

    @Override
    public void registrarErrorConexion(String motivo) {
        mensajeError = motivo;
        estadoConexion = EstadoConexion.ERROR_CONEXION;
        notificarObservers(TipoActualizacionModelo.ESTADO_CONEXION);
    }

    @Override
    public void agregarJugador(JugadorDTO jugador) {
        if (jugador == null) {
            return;
        }
        for (int i = 0; i < jugadores.size(); i++) {
            if (Objects.equals(jugadores.get(i).getIdJugador(), jugador.getIdJugador())) {
                jugadores.set(i, jugador);
                notificarObservers(TipoActualizacionModelo.SALA_ACTUALIZADA);
                return;
            }
        }
        jugadores.add(jugador);
        notificarObservers(TipoActualizacionModelo.SALA_ACTUALIZADA);
    }

    @Override
    public void agregarSolicitud(SolicitudEntrante solicitud) {
        if (solicitud == null) {
            return;
        }
        solicitudesEntrantes.removeIf(s -> s.getIdSolicitud() == solicitud.getIdSolicitud());
        solicitudesEntrantes.add(solicitud);
        notificarObservers(TipoActualizacionModelo.SOLICITUDES_ACTUALIZADAS);
    }

    @Override
    public void quitarSolicitud(long idSolicitud) {
        if (solicitudesEntrantes.removeIf(s -> s.getIdSolicitud() == idSolicitud)) {
            notificarObservers(TipoActualizacionModelo.SOLICITUDES_ACTUALIZADAS);
        }
    }

    @Override
    public String getNombreJugador() { return nombreJugador; }

    @Override
    public EstadoConexion getEstadoConexion() { return estadoConexion; }

    @Override
    public JugadorDTO getJugadorLocal() { return jugadorLocal; }

    @Override
    public JugadorDTO getAnfitrion() { return anfitrion; }

    @Override
    public List<JugadorDTO> getJugadores() { return List.copyOf(jugadores); }

    @Override
    public List<SolicitudEntrante> getSolicitudesEntrantes() { return List.copyOf(solicitudesEntrantes); }

    @Override
    public ConfiguracionPartidaDTO getConfiguracionPartida() { return configuracionPartida; }

    @Override
    public String getMensajeError() { return mensajeError; }

    @Override
    public boolean esAnfitrion() {
        return jugadorLocal != null && jugadorLocal.equals(anfitrion);
    }

    @Override
    public boolean puedeIniciarPartida() {
        return esAnfitrion() && estadoConexion == EstadoConexion.EN_SALA && jugadores.size() >= MIN_JUGADORES;
    }

    @Override
    public void iniciarPartida(PartidaIniciadaDTO dto) {
        if (dto == null || !Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        jugadores.clear();
        if (dto.getJugadores() != null) {
            jugadores.addAll(dto.getJugadores());
        }
        solicitudesEntrantes.clear();
        idJugadorActual = dto.getIdJugadorEnTurno();
        fichas.clear();
        if (dto.getFichas() != null) {
            dto.getFichas().forEach(this::registrarFicha);
        }
        mensajeError = null;
        estadoConexion = EstadoConexion.EN_PARTIDA;
        notificarObservers(TipoActualizacionModelo.PARTIDA_INICIADA);
    }

    @Override
    public void registrarInicioRechazado(String motivo) {
        mensajeError = motivo;
        notificarObservers(TipoActualizacionModelo.INICIO_RECHAZADO);
    }

    @Override
    public void actualizarFichas(FichaMovidaDTO dto) {
        if (!Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        dto.getFichasCambiadas().forEach(this::registrarFicha);
        fichasMovibles = List.copyOf(dto.getFichasMovibles());
        ultimoMovimiento = dto;
        ultimaCaptura = dto.isHuboCaptura();
        idUltimaFichaCapturada = dto.getIdFichaCapturada();
        bonoPendiente = dto.isBonoPendiente();
        valorBono = dto.getValorBono();
        bonoPerdido = dto.isBonoPerdido();
        boolean esBonoDeCaptura = Integer.valueOf(20).equals(dto.getValorBono());
        bonoCapturaPendiente = dto.isBonoPendiente() && esBonoDeCaptura;
        valorBonoCaptura = bonoCapturaPendiente ? 20 : null;
        bonoCapturaPerdido = dto.isBonoPerdido() && esBonoDeCaptura;
        ultimoError = null;
        notificarObservers(TipoActualizacionModelo.FICHA_MOVIDA);
    }

    @Override
    public List<FichaDTO> getFichas() {
        return List.copyOf(fichas.values());
    }

    @Override
    public FichaMovidaDTO getUltimoMovimiento() {
        return ultimoMovimiento;
    }

    @Override
    public void actualizarFichaIncorporada(FichaIncorporadaDTO dto) {
        if (dto == null || !Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        registrarFicha(dto.getFichaIncorporada());
        registrarFicha(dto.getFichaCapturada());
        fichasMovibles = List.copyOf(dto.getFichasMovibles());
        ultimaIncorporacion = dto;
        ultimoError = null;
        notificarObservers(TipoActualizacionModelo.FICHA_INCORPORADA);
    }

    @Override
    public void registrarIncorporacionRechazada(IncorporacionRechazadaDTO dto) {
        if (dto == null) {
            return;
        }
        if (dto.getIdPartida() != null && !Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        this.ultimoError = dto.getMotivo();
        notificarObservers(TipoActualizacionModelo.INCORPORACION_RECHAZADA);
    }

    @Override
    public FichaIncorporadaDTO getUltimaIncorporacion() {
        return ultimaIncorporacion;
    }

    @Override
    public void registrarMovimientoRechazado(MovimientoRechazadoDTO dto) {
        if (dto.getIdPartida() != null && !Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        ultimoError = dto.getMotivo();
        notificarObservers(TipoActualizacionModelo.MOVIMIENTO_RECHAZADO);
    }

    @Override
    public void actualizarUsuarioConfigurado(UsuarioConfiguradoDTO dto) {
        if (dto == null || idPartida == null || !Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        JugadorDTO jugadorActualizado = dto.getJugador();
        if (jugadorActualizado == null) {
            return;
        }
        for (int i = 0; i < jugadores.size(); i++) {
            JugadorDTO jugador = jugadores.get(i);
            if (Objects.equals(jugador.getIdJugador(), jugadorActualizado.getIdJugador())) {
                jugadores.set(i, jugadorActualizado);
                break;
            }
        }

        if (jugadorLocal != null && Objects.equals(jugadorLocal.getIdJugador(), jugadorActualizado.getIdJugador())) {
            jugadorLocal = jugadorActualizado;
            errorConfiguracionUsuario = null;
        }
        if (anfitrion != null && Objects.equals(anfitrion.getIdJugador(), jugadorActualizado.getIdJugador())) {
            anfitrion = jugadorActualizado;
        }

        ultimoUsuarioConfigurado = dto;
        notificarObservers(TipoActualizacionModelo.USUARIO_CONFIGURADO);
    }

    @Override
    public void registrarConfiguracionUsuarioRechazada(ConfiguracionUsuarioRechazadaDTO dto) {
        if (dto == null) {
            return;
        }
        if (dto.getIdPartida() != null && !Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        errorConfiguracionUsuario = dto.getMotivo();
        notificarObservers(TipoActualizacionModelo.CONFIGURACION_USUARIO_RECHAZADA);
    }

    @Override
    public UsuarioConfiguradoDTO getUltimoUsuarioConfigurado() {
        return ultimoUsuarioConfigurado;
    }

    @Override
    public String getErrorConfiguracionUsuario() {
        return errorConfiguracionUsuario;
    }

    private void registrarFicha(FichaDTO ficha) {
        if (ficha != null) {
            fichas.put(ficha.getIdFicha(), ficha);
        }
    }
}