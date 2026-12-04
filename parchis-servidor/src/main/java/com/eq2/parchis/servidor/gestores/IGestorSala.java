package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoConexion;

/**
 * Contrato de la sala de espera de la partida (H3).
 */
public interface IGestorSala {

    ResultadoConexion conectarJugador(long idConexion, String nombre);

    ResultadoConexion responderSolicitud(long idConexionAnfitrion, long idSolicitud, boolean aceptada);
}
