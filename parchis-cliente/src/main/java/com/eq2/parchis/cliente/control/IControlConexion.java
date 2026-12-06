package com.eq2.parchis.cliente.control;

import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.dtos.ConfiguracionPartidaDTO;
import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;
import com.eq2.parchis.comunes.dtos.SalaDTO;
import com.eq2.parchis.comunes.dtos.SolicitudAnfitrionDTO;

/**
 * Contrato del controlador del CU Conectar partida.
 */
public interface IControlConexion {

    // Solicitudes provenientes de la vista.
    void solicitarConexion(String nombre, String host, int puerto);
    void crearPartida(String nombre, String host, int puerto, ConfiguracionPartidaDTO configuracion);
    void cancelarCreacion();
    void responderSolicitud(long idSolicitud, boolean aceptada);
    void iniciarPartida();

    // Respuestas provenientes del servidor.
    void ingresoConfirmado(SalaDTO sala);
    void solicitudRecibida(SolicitudAnfitrionDTO solicitud);
    void jugadorUnido(JugadorDTO jugador);
    void partidaConfigurada(Long idPartida, ConfiguracionPartidaDTO configuracion);
    void configuracionRechazada(String motivo);
    void falloConexion(String mensaje);
    void partidaIniciada(PartidaIniciadaDTO partida);
    void inicioRechazado(String motivo);
}
