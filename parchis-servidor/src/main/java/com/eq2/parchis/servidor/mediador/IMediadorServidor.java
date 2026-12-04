package com.eq2.parchis.servidor.mediador;

import com.eq2.parchis.comunes.dtos.SolicitudLanzarDadoDTO;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoConexion;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoLanzamiento;

/**
 * Contrato de acceso a las operaciones
 * disponibles en el servidor.
 */
public interface IMediadorServidor {

    ResultadoLanzamiento lanzarDado(SolicitudLanzarDadoDTO solicitud, Long idJugador);

    // H3
    ResultadoConexion conectarJugador(long idConexion, String nombre);

    // H3
    ResultadoConexion responderSolicitud(long idConexionAnfitrion, long idSolicitud, boolean aceptada);
}
