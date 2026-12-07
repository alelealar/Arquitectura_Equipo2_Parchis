package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.catalogos.CatalogoAvatares;
import com.eq2.parchis.comunes.catalogos.CatalogoColores;
import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.dtos.ConfiguracionPartidaDTO;
import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;
import com.eq2.parchis.comunes.dtos.SalaDTO;
import com.eq2.parchis.comunes.dtos.SolicitudAnfitrionDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoPartida;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.dominio.ConfiguracionPartida;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoConexion;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoInicio;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Administra quién entra a la partida antes de iniciarla.
 * El primero en conectarse es el anfitrión; los demás esperan su aprobación.
 */
public class GestorSala implements IGestorSala {

    private static final int MIN_JUGADORES = 2;
    private static final int MAX_JUGADORES = 4;

    private static final List<ColorJugador> COLORES =
            List.of(ColorJugador.ROJO, ColorJugador.AZUL, ColorJugador.VERDE, ColorJugador.AMARILLO);

    private final Partida partida;
    private final Map<Long, Jugador> jugadoresPorConexion = new LinkedHashMap<>();
    private final Map<Long, SolicitudPendiente> solicitudesPendientes = new LinkedHashMap<>();
    private Long idConexionAnfitrion;
    private ResultadoInicio ultimoInicioAutomatico;
    private long siguienteIdJugador = 1;
    private long siguienteIdSolicitud = 1;

    public GestorSala(Partida partida) {
        this.partida = Objects.requireNonNull(partida);
    }

    @Override
    public synchronized ResultadoConexion conectarJugador(long idConexion, String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (jugadoresPorConexion.containsKey(idConexion)) {
            throw new IllegalStateException("La conexión ya está en la sala.");
        }
        if (partida.getEstadoPartida() != EstadoPartida.EN_ESPERA) {
            throw new IllegalStateException("La partida ya inició.");
        }
        if (partida.getJugadores().size() >= MAX_JUGADORES) {
            throw new IllegalStateException("La sala ya alcanzó el máximo de 4 jugadores.");
        }
        String limpio = nombre.trim();
        if (idConexionAnfitrion == null) {
            return admitir(idConexion, limpio);
        }
        SolicitudPendiente solicitud = new SolicitudPendiente(siguienteIdSolicitud++, idConexion, limpio);
        solicitudesPendientes.put(solicitud.getIdSolicitud(), solicitud);
        return ResultadoConexion.pendiente(idConexion, idConexionAnfitrion,
                new SolicitudAnfitrionDTO(solicitud.getIdSolicitud(), limpio));
    }

    @Override
    public synchronized ResultadoConexion responderSolicitud(long idConexionAnfitrion, long idSolicitud,
                                                             boolean aceptada) {
        if (!Objects.equals(this.idConexionAnfitrion, idConexionAnfitrion)) {
            throw new IllegalStateException("Solo el anfitrión puede responder solicitudes.");
        }
        SolicitudPendiente solicitud = solicitudesPendientes.remove(idSolicitud);
        if (solicitud == null) {
            throw new IllegalStateException("La solicitud ya no existe.");
        }
        if (!aceptada) {
            return ResultadoConexion.rechazado(solicitud.getIdConexion());
        }
        if (partida.getJugadores().size() >= MAX_JUGADORES) {
            throw new IllegalStateException("La sala ya alcanzó el máximo de 4 jugadores.");
        }
        return admitir(solicitud.getIdConexion(), solicitud.getNombreJugador());
    }

    @Override
    public synchronized List<Long> configurarPartida(long idConexionAnfitrion, long idPartida,
                                                     ConfiguracionPartidaDTO configuracion) {
        if (!Objects.equals(this.idConexionAnfitrion, idConexionAnfitrion)) {
            throw new IllegalStateException("Solo el anfitrión puede configurar la partida.");
        }
        if (!Objects.equals(partida.getIdPartida(), idPartida)) {
            throw new IllegalArgumentException("La configuración corresponde a otra partida.");
        }
        if (partida.getEstadoPartida() != EstadoPartida.EN_ESPERA) {
            throw new IllegalStateException("La configuración solo se puede cambiar antes de iniciar.");
        }
        if (configuracion == null) {
            throw new IllegalArgumentException("La configuración es obligatoria.");
        }
        partida.setConfiguracionPartida(new ConfiguracionPartida(configuracion));
        return new ArrayList<>(jugadoresPorConexion.keySet());
    }

    @Override
    public synchronized ResultadoInicio iniciarPartida(long idConexionAnfitrion) {
        if (!Objects.equals(this.idConexionAnfitrion, idConexionAnfitrion)) {
            throw new IllegalStateException("Solo el anfitrión puede iniciar la partida.");
        }
        return ejecutarInicioInterno();
    }

    public synchronized ResultadoInicio consumirInicioAutomatico() {
        ResultadoInicio inicio = this.ultimoInicioAutomatico;
        this.ultimoInicioAutomatico = null;
        return inicio;
    }

    private ColorJugador siguienteColorPersonalizado(ColorJugador colorLogico) {
        boolean ocupado = partida.getJugadores()
                .stream()
                .anyMatch(j -> j.getColorPersonalizado() == colorLogico);

        if (!ocupado) {
            return colorLogico;
        }

        return CatalogoColores.obtenerColoresPersonalizables().stream()
                .filter(color ->
                        partida.getJugadores()
                                .stream()
                                .noneMatch(j -> j.getColorPersonalizado() == color)
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("No hay colores disponibles.")
                );
    }

    private String siguienteAvatar() {
        return CatalogoAvatares.obtenerAvatares()
                .stream()
                .filter(avatar ->
                        partida.getJugadores()
                                .stream()
                                .noneMatch(j ->
                                        Objects.equals(j.getAvatar(), avatar)
                                )
                )
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("No hay avatares disponibles.")
                );
    }

    private ResultadoInicio ejecutarInicioInterno() {
        if (partida.getJugadores().size() < MIN_JUGADORES) {
            throw new IllegalStateException("Se requieren al menos 2 jugadores para iniciar la partida.");
        }
        partida.iniciarPartida();
        solicitudesPendientes.clear();
        List<JugadorDTO> jugadores = partida.getJugadores().stream().map(this::convertir).toList();
        Long idJugadorEnTurno = partida.getTurnoActual().getJugadorActual().getIdJugador();
        PartidaIniciadaDTO dto = new PartidaIniciadaDTO(partida.getIdPartida(), jugadores, idJugadorEnTurno,
                ConversorFichas.todas(partida));
        return new ResultadoInicio(dto, new ArrayList<>(jugadoresPorConexion.keySet()));
    }

    private ResultadoConexion admitir(long idConexion, String nombre) {
        Jugador jugador = new Jugador(siguienteIdJugador++, nombre, siguienteColor(), CatalogoAvatares.obtenerAvatarPorDefecto());
        partida.agregarJugador(jugador);
        if (idConexionAnfitrion == null) {
            partida.setAnfitrion(jugador);
            idConexionAnfitrion = idConexion;
        }
        List<Long> conexionesEnSala = new ArrayList<>(jugadoresPorConexion.keySet());
        jugadoresPorConexion.put(idConexion, jugador);
        JugadorDTO dto = convertir(jugador);
        ResultadoConexion resultado = ResultadoConexion.admitido(idConexion, dto, crearSala(dto), conexionesEnSala);

        if (partida.getJugadores().size() == MAX_JUGADORES && partida.getEstadoPartida() == EstadoPartida.EN_ESPERA) {
            this.ultimoInicioAutomatico = ejecutarInicioInterno();
        }
        return resultado;
    }

    private ColorJugador siguienteColor() {
        for (ColorJugador color : COLORES) {
            boolean usado = partida.getJugadores().stream().anyMatch(j -> j.getColor() == color);
            if (!usado) {
                return color;
            }
        }
        throw new IllegalStateException("No hay colores disponibles.");
    }

    private SalaDTO crearSala(JugadorDTO jugadorLocal) {
        List<JugadorDTO> jugadores = partida.getJugadores().stream().map(this::convertir).toList();
        return new SalaDTO(partida.getIdPartida(), jugadorLocal, convertir(partida.getAnfitrion()), jugadores,
                partida.getConfiguracionPartida().toDTO());
    }

    private JugadorDTO convertir(Jugador jugador) {
        return new JugadorDTO(jugador.getIdJugador(), jugador.getNombre(), jugador.getColor(), jugador.getAvatar(), jugador.getColorPersonalizado());
    }
}