package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.dtos.SolicitudConfigurarUsuarioDTO;
import com.eq2.parchis.comunes.dtos.UsuarioConfiguradoDTO;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;

/**
 * Define las operaciones para configurar un usuario.
 *
 */
public interface IGestorConfigurarUsuario {

    UsuarioConfiguradoDTO configurarUsuario(Partida partida, Jugador jugador, SolicitudConfigurarUsuarioDTO solicitud);
}