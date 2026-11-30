package Servidor;

import Dominio.Jugador;
import Dominio.Partida;
import ENUM.ColorJugador;
import ENUM.EstadoPartida;
import ENUM.MotivoRechazo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Lógica del lado del servidor para el caso de uso "Conectarse a partida".
 * Valida las solicitudes de conexión (estado de la partida, nombre repetido y cupo),
 * administra las solicitudes pendientes del anfitrión y registra a los jugadores
 * admitidos en la {@link Partida}.
 *
 * El primer jugador en conectarse se registra como anfitrión sin necesitar aprobación;
 * los siguientes quedan como solicitudes pendientes hasta que el anfitrión responda.
 *
 * @author Equipo 2
 */
public class GestorSala {

    /** Cantidad máxima de jugadores que admite una partida. */
    public static final int MAX_JUGADORES = 4;

    /** Colores que se asignan a los jugadores según su orden de llegada. */
    private static final List<ColorJugador> COLORES_POR_LLEGADA = Arrays.asList(
            ColorJugador.ROJO, ColorJugador.AZUL, ColorJugador.AMARILLO, ColorJugador.VERDE);

    /** Partida a la que se están uniendo los jugadores. */
    private final Partida partida;

    /** Solicitudes válidas que esperan la respuesta del anfitrión. */
    private final List<SolicitudPendiente> solicitudesPendientes;

    public GestorSala(Partida partida) {
        this.partida = partida;
        this.solicitudesPendientes = new ArrayList<>();
    }

    /**
     * Procesa la solicitud de conexión de un jugador (pasos 7 al 10 del flujo principal).
     *
     * @param idConexion Identificador de la conexión del solicitante.
     * @param nombre     Nombre con el que desea entrar a la partida.
     * @return ADMITIDO si es el primer jugador, PENDIENTE si espera al anfitrión
     *         o RECHAZADO con su motivo.
     */
    public ResultadoConexion conectarJugador(long idConexion, String nombre) {
        // Paso 7: la partida debe estar "En espera"
        if (partida.getEstadoPartida() != EstadoPartida.EN_ESPERA) {
            return ResultadoConexion.rechazado(idConexion, MotivoRechazo.PARTIDA_EN_CURSO);
        }
        // Paso 8: el nombre no debe estar en uso (también se revisan las solicitudes
        // pendientes para no aceptar a dos jugadores con el mismo nombre)
        if (partida.existeNombre(nombre) || existeNombreEnPendientes(nombre)) {
            return ResultadoConexion.rechazado(idConexion, MotivoRechazo.NOMBRE_DUPLICADO);
        }
        // Paso 9: la partida debe tener menos de 4 jugadores
        if (partida.getJugadores().size() >= MAX_JUGADORES) {
            return ResultadoConexion.rechazado(idConexion, MotivoRechazo.SALA_LLENA);
        }
        // El primer jugador crea la partida y queda como anfitrión, sin aprobación
        if (partida.getAnfitrion() == null) {
            Jugador anfitrion = registrarJugador(idConexion, nombre);
            partida.setAnfitrion(anfitrion);
            return ResultadoConexion.admitido(idConexion, anfitrion);
        }
        // Paso 10: se registra la solicitud como pendiente
        solicitudesPendientes.add(new SolicitudPendiente(idConexion, nombre));
        return ResultadoConexion.pendiente(idConexion);
    }

    /**
     * Procesa la respuesta del anfitrión a una solicitud pendiente (pasos 12 y 13).
     *
     * @param idAnfitrion  Conexión del anfitrión que responde.
     * @param idSolicitud  Solicitud que se responde (coincide con la conexión del solicitante).
     * @param aceptada     true si el anfitrión presionó "Aceptar".
     * @return ADMITIDO con el jugador registrado, o RECHAZADO con su motivo.
     */
    public ResultadoConexion responderSolicitud(long idAnfitrion, long idSolicitud, boolean aceptada) {
        if (partida.getAnfitrion() == null || partida.getAnfitrion().getIdJugador() != idAnfitrion) {
            throw new IllegalArgumentException("Solo el anfitrión puede responder solicitudes.");
        }
        SolicitudPendiente solicitud = buscarSolicitud(idSolicitud);
        if (solicitud == null) {
            throw new IllegalArgumentException("No existe la solicitud pendiente " + idSolicitud);
        }
        // Paso 12: se retira la solicitud pendiente
        solicitudesPendientes.remove(solicitud);

        if (!aceptada) {
            return ResultadoConexion.rechazado(idSolicitud, MotivoRechazo.RECHAZADA_POR_ANFITRION);
        }
        // Paso 12: se vuelve a verificar que haya cupo (y que la partida siga en espera)
        if (partida.getEstadoPartida() != EstadoPartida.EN_ESPERA) {
            return ResultadoConexion.rechazado(idSolicitud, MotivoRechazo.PARTIDA_EN_CURSO);
        }
        if (partida.getJugadores().size() >= MAX_JUGADORES) {
            return ResultadoConexion.rechazado(idSolicitud, MotivoRechazo.SALA_LLENA);
        }
        // Paso 13: se registra al jugador en orden de llegada
        Jugador jugador = registrarJugador(solicitud.getIdConexion(), solicitud.getNombreJugador());
        return ResultadoConexion.admitido(idSolicitud, jugador);
    }

    /**
     * Crea al jugador (color y avatar según su orden de llegada) y lo agrega a la partida.
     * El id del jugador es el mismo de su conexión.
     */
    private Jugador registrarJugador(long idConexion, String nombre) {
        Jugador jugador = new Jugador();
        jugador.setIdJugador(idConexion);
        jugador.setNombre(nombre);
        jugador.setColor(siguienteColorLibre());
        // Avatar mockeado: todavía no hay selección de avatar
        jugador.setAvatar("avatar" + (partida.getJugadores().size() + 1) + ".png");
        partida.agregarJugador(jugador);
        return jugador;
    }

    private ColorJugador siguienteColorLibre() {
        for (ColorJugador color : COLORES_POR_LLEGADA) {
            boolean usado = false;
            for (Jugador j : partida.getJugadores()) {
                if (j.getColor() == color) {
                    usado = true;
                    break;
                }
            }
            if (!usado) {
                return color;
            }
        }
        return null;
    }

    private boolean existeNombreEnPendientes(String nombre) {
        for (SolicitudPendiente s : solicitudesPendientes) {
            if (s.getNombreJugador().equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    private SolicitudPendiente buscarSolicitud(long idSolicitud) {
        for (SolicitudPendiente s : solicitudesPendientes) {
            if (s.getIdConexion() == idSolicitud) {
                return s;
            }
        }
        return null;
    }

    public Partida getPartida() {
        return partida;
    }

    public Jugador getAnfitrion() {
        return partida.getAnfitrion();
    }

    public List<Jugador> getJugadores() {
        return new ArrayList<>(partida.getJugadores());
    }

    public List<SolicitudPendiente> getSolicitudesPendientes() {
        return solicitudesPendientes;
    }
}
