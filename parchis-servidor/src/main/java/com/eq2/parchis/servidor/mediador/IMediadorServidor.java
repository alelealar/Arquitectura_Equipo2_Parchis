package com.eq2.parchis.servidor.mediador;

import com.eq2.parchis.comunes.dtos.SolicitudLanzarDadoDTO;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoConexion;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoInicio;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoLanzamiento;

/**
 * Contrato de acceso a las operaciones
 * disponibles en el servidor.
 */
public interface IMediadorServidor {

    ResultadoLanzamiento lanzarDado(SolicitudLanzarDadoDTO solicitud, Long idJugador);

    // H3: un jugador pide entrar a la sala.
    ResultadoConexion conectarJugador(long idConexion, String nombre);

    // H3: el anfitrión acepta o rechaza una solicitud de ingreso.
    ResultadoConexion responderSolicitud(long idConexionAnfitrion, long idSolicitud, boolean aceptada);

    // H3: el anfitrión inicia la partida con los jugadores de la sala.
    ResultadoInicio iniciarPartida(long idConexionAnfitrion);
}
