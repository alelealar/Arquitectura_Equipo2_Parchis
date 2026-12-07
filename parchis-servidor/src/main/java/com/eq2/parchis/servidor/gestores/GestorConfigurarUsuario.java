package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.catalogos.CatalogoAvatares;
import com.eq2.parchis.comunes.catalogos.CatalogoColores;
import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.dtos.SolicitudConfigurarUsuarioDTO;
import com.eq2.parchis.comunes.dtos.UsuarioConfiguradoDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoPartida;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;

import java.util.Objects;

/**
 * Administra la configuración del color personalizado
 * y avatar de los jugadores.
 */
public class GestorConfigurarUsuario implements IGestorConfigurarUsuario {

    @Override
    public UsuarioConfiguradoDTO configurarUsuario(Partida partida, Jugador jugador, SolicitudConfigurarUsuarioDTO solicitud) {
        validarPartida(partida, solicitud);
        validarJugador(partida, jugador);
        validarColor(partida, jugador, solicitud.getColor());
        validarAvatar(partida, jugador, solicitud.getAvatar());
        jugador.setColorPersonalizado(solicitud.getColor());
        jugador.setAvatar(solicitud.getAvatar());
        JugadorDTO jugadorDTO = new JugadorDTO(
                jugador.getIdJugador(),
                jugador.getNombre(),
                jugador.getColor(),
                jugador.getAvatar(),
                jugador.getColorPersonalizado()
        );
        return new UsuarioConfiguradoDTO(partida.getIdPartida(), jugadorDTO);
    }

    /**
     * Valida que la partida exista y permita modificaciones.
     */
    private void validarPartida(Partida partida, SolicitudConfigurarUsuarioDTO solicitud) {
        if (partida == null) {
            throw new IllegalArgumentException("La partida no existe.");
        }

        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud es obligatoria.");
        }

        if (!Objects.equals(partida.getIdPartida(), solicitud.getIdPartida())) {
            throw new IllegalArgumentException("La solicitud corresponde a otra partida.");
        }
        if (partida.getEstadoPartida() != EstadoPartida.EN_ESPERA) {
            throw new IllegalStateException("Solo puedes configurar tu usuario " + "antes de iniciar la partida.");
        }
    }

    /**
     * Valida que el jugador pertenezca a la partida.
     */
    private void validarJugador(Partida partida, Jugador jugador) {
        if (jugador == null || jugador.getIdJugador() == null) {
            throw new IllegalArgumentException("El jugador no existe.");
        }
        if (!partida.getJugadores().contains(jugador)) {
            throw new IllegalArgumentException("El jugador no pertenece a la partida.");
        }
    }

    /**
     * Valida que el color personalizado exista
     * y no esté ocupado por otro jugador.
     */
    private void validarColor(Partida partida, Jugador jugador, ColorJugador color) {
        if (!CatalogoColores.esColorPersonalizable(color)) {
            throw new IllegalArgumentException("El color seleccionado no es válido.");
        }
        boolean colorOcupado = partida.getJugadores()
                .stream()
                .anyMatch(otro -> !Objects.equals(otro.getIdJugador(), jugador.getIdJugador()) && otro.getColorPersonalizado() == color);

        if (colorOcupado) {
            throw new IllegalStateException("El color seleccionado ya está ocupado.");
        }
    }

    /**
     * Valida que el avatar exista y no esté
     * ocupado por otro jugador.
     */
    private void validarAvatar(Partida partida, Jugador jugador, String avatar) {
        if (!CatalogoAvatares.esValido(avatar)) {
            throw new IllegalArgumentException("El avatar seleccionado no es válido.");
        }

        boolean avatarOcupado = partida.getJugadores()
                .stream()
                .anyMatch(otro -> !Objects.equals(otro.getIdJugador(), jugador.getIdJugador()) && Objects.equals(otro.getAvatar(), avatar));

        if (avatarOcupado) {
            throw new IllegalStateException("El avatar seleccionado ya está ocupado.");
        }
    }
}