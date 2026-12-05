package com.eq2.parchis.cliente.modelo;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.dtos.TurnoCambiadoDTO;
import com.eq2.parchis.comunes.dtos.PenalizacionDTO;
import com.eq2.parchis.comunes.dtos.LanzamientoRechazadoDTO;
import com.eq2.parchis.comunes.dtos.MovimientoRechazadoDTO;
import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.dtos.SalaDTO;
import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;
import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;
import com.eq2.parchis.comunes.dtos.FichaIncorporadaDTO;
import com.eq2.parchis.comunes.dtos.IncorporacionRechazadaDTO;

import java.util.List;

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
    boolean esAnfitrion();

    // Inicio de la partida
    void iniciarPartida(PartidaIniciadaDTO dto);
    void registrarInicioRechazado(String motivo);
    String getMensajeError();
    boolean puedeIniciarPartida();

    // Fichas en el tablero
    void actualizarFichas(FichaMovidaDTO dto);
    List<FichaDTO> getFichas();
    FichaMovidaDTO getUltimoMovimiento();
    void actualizarFichaIncorporada(FichaIncorporadaDTO dto);
    void registrarIncorporacionRechazada(IncorporacionRechazadaDTO dto);
    FichaIncorporadaDTO getUltimaIncorporacion();

    // Guarda el motivo en el último error.
    void registrarMovimientoRechazado(MovimientoRechazadoDTO dto);
}