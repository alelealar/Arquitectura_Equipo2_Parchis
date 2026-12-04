package com.eq2.parchis.servidor.resultadosOperaciones;

import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.dtos.SalaDTO;
import com.eq2.parchis.comunes.dtos.SolicitudAnfitrionDTO;

import java.util.List;

/**
 * Agrupa lo que el manejador necesita para notificar una operación de la sala (H3).
 */
public class ResultadoConexion {

    private final TipoResultado tipo;
    private final Long idConexionSolicitante;
    private final Long idConexionAnfitrion;
    private final SolicitudAnfitrionDTO solicitud;
    private final JugadorDTO jugador;
    private final SalaDTO sala;
    private final List<Long> conexionesEnSala;

    private ResultadoConexion(TipoResultado tipo, Long idConexionSolicitante, Long idConexionAnfitrion,
                              SolicitudAnfitrionDTO solicitud, JugadorDTO jugador, SalaDTO sala,
                              List<Long> conexionesEnSala) {
        this.tipo = tipo;
        this.idConexionSolicitante = idConexionSolicitante;
        this.idConexionAnfitrion = idConexionAnfitrion;
        this.solicitud = solicitud;
        this.jugador = jugador;
        this.sala = sala;
        this.conexionesEnSala = conexionesEnSala != null ? List.copyOf(conexionesEnSala) : List.of();
    }

    // conexionesEnSala: los jugadores que ya estaban y deben enterarse del nuevo.
    public static ResultadoConexion admitido(Long idConexion, JugadorDTO jugador, SalaDTO sala,
                                             List<Long> conexionesEnSala) {
        return new ResultadoConexion(TipoResultado.ADMITIDO, idConexion, null, null, jugador, sala, conexionesEnSala);
    }

    public static ResultadoConexion pendiente(Long idConexion, Long idConexionAnfitrion,
                                              SolicitudAnfitrionDTO solicitud) {
        return new ResultadoConexion(TipoResultado.PENDIENTE, idConexion, idConexionAnfitrion, solicitud,
                null, null, null);
    }

    public static ResultadoConexion rechazado(Long idConexion) {
        return new ResultadoConexion(TipoResultado.RECHAZADO, idConexion, null, null, null, null, null);
    }

    public TipoResultado getTipo() {
        return tipo;
    }

    public Long getIdConexionSolicitante() {
        return idConexionSolicitante;
    }

    public Long getIdConexionAnfitrion() {
        return idConexionAnfitrion;
    }

    public SolicitudAnfitrionDTO getSolicitud() {
        return solicitud;
    }

    public JugadorDTO getJugador() {
        return jugador;
    }

    public SalaDTO getSala() {
        return sala;
    }

    public List<Long> getConexionesEnSala() {
        return conexionesEnSala;
    }
}
