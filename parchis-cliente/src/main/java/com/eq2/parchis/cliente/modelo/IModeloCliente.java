package com.eq2.parchis.cliente.modelo;

import com.eq2.parchis.comunes.dtos.*;
import com.eq2.parchis.comunes.enums.ColorJugador;

import java.util.List;
import java.util.Map;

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

    // Sala
    void setNombreJugador(String nombre);
    void setEstadoConexion(EstadoConexion estado);
    void actualizarSala(SalaDTO sala);
    void actualizarConfiguracion(Long idPartida, ConfiguracionPartidaDTO configuracion);
    void registrarConfiguracionRechazada(String motivo);
    void registrarErrorConexion(String motivo);
    void agregarJugador(JugadorDTO jugador);
    void agregarSolicitud(SolicitudEntrante solicitud);
    void quitarSolicitud(long idSolicitud);

    // Consultas de la sala
    String getNombreJugador();
    EstadoConexion getEstadoConexion();
    JugadorDTO getJugadorLocal();
    JugadorDTO getAnfitrion();
    List<JugadorDTO> getJugadores();
    List<SolicitudEntrante> getSolicitudesEntrantes();
    ConfiguracionPartidaDTO getConfiguracionPartida();
    boolean esAnfitrion();

    // Inicio de la partida
    void iniciarPartida(PartidaIniciadaDTO dto);
    void registrarInicioRechazado(String motivo);
    String getMensajeError();
    boolean puedeIniciarPartida();

    // Fin de la partida
    void finalizarPartida(PartidaFinalizadaDTO dto);
    boolean isPartidaFinalizada();
    PartidaFinalizadaDTO getResultadoFinalPartida();

    // Bono por captura
    boolean isBonoCapturaPendiente();
    Integer getValorBonoCaptura();

    // Fichas en el tablero
    void actualizarFichas(FichaMovidaDTO dto);
    List<FichaDTO> getFichas();
    FichaMovidaDTO getUltimoMovimiento();
    void actualizarFichaIncorporada(FichaIncorporadaDTO dto);
    void registrarIncorporacionRechazada(IncorporacionRechazadaDTO dto);
    FichaIncorporadaDTO getUltimaIncorporacion();

    // Guarda el motivo en el último error.
    void registrarMovimientoRechazado(MovimientoRechazadoDTO dto);

    // Configuración de usuario
    void actualizarUsuarioConfigurado(UsuarioConfiguradoDTO dto);
    void registrarConfiguracionUsuarioRechazada(ConfiguracionUsuarioRechazadaDTO dto);
    UsuarioConfiguradoDTO getUltimoUsuarioConfigurado();
    String getErrorConfiguracionUsuario();

    // Preferencias visuales del jugador local
    void asignarPreferenciaVisual(Long idJugador, ColorJugador color);
    void eliminarPreferenciaVisual(Long idJugador);
    void limpiarPreferenciasVisuales();
    Map<Long, ColorJugador> getPreferenciasVisuales();
    ColorJugador obtenerColorVisual(Long idJugador);
    boolean estaColorVisualOcupado(Long idJugador, ColorJugador color);
}
