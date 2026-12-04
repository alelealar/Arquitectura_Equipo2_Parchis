package com.eq2.parchis.cliente.control;

import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;
import com.eq2.parchis.comunes.dtos.SalaDTO;
import com.eq2.parchis.comunes.dtos.SolicitudAnfitrionDTO;

/**
 * Contrato del controlador del CU Conectar partida (H3).
 */
public interface IControlConexion {

    // Solicitudes provenientes de la vista.
    void solicitarConexion(String nombre, String host, int puerto);
    void responderSolicitud(long idSolicitud, boolean aceptada);
    void iniciarPartida();

    // Respuestas provenientes del servidor.
    void ingresoConfirmado(SalaDTO sala);
    void solicitudRecibida(SolicitudAnfitrionDTO solicitud);
    void jugadorUnido(JugadorDTO jugador);
    void partidaIniciada(PartidaIniciadaDTO partida);
    void inicioRechazado(String motivo);
}
