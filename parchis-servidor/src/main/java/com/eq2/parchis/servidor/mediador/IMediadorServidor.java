package com.eq2.parchis.servidor.mediador;

import com.eq2.parchis.comunes.dtos.SolicitudIncorporarFichaDTO;
import com.eq2.parchis.comunes.dtos.SolicitudLanzarDadoDTO;
import com.eq2.parchis.comunes.dtos.ConfiguracionPartidaDTO;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoConexion;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoInicio;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoLanzamiento;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoMovimiento;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoIncorporacion;
import com.eq2.parchis.comunes.dtos.SolicitudMoverFichaDTO;

import java.util.List;

/**
 * Contrato de acceso a las operaciones
 * disponibles en el servidor.
 */
public interface IMediadorServidor {

    ResultadoLanzamiento lanzarDado(SolicitudLanzarDadoDTO solicitud, Long idJugador);

    // Un jugador pide entrar a la sala.
    ResultadoConexion conectarJugador(long idConexion, String nombre);

    // El anfitrión acepta o rechaza una solicitud de ingreso.
    ResultadoConexion responderSolicitud(long idConexionAnfitrion, long idSolicitud, boolean aceptada);

    List<Long> configurarPartida(long idConexionAnfitrion, long idPartida, ConfiguracionPartidaDTO configuracion);

    // El anfitrión inicia la partida con los jugadores de la sala.
    ResultadoInicio iniciarPartida(long idConexionAnfitrion);

    // El jugador en turno mueve una de sus fichas con el movimiento pendiente.
    ResultadoMovimiento moverFicha(SolicitudMoverFichaDTO solicitud, Long idJugador);

    ResultadoIncorporacion incorporarFicha(SolicitudIncorporarFichaDTO solicitud, Long idJugador);

}
