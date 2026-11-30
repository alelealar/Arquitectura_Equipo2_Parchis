package Dominio;

import ENUM.EstadoConexion;
import ENUM.MotivoRechazo;
import Modelo.IModeloCliente;
import Modelo.IObserver;

import java.util.ArrayList;
import java.util.List;

/**
 * Modelo del lado del cliente para el caso de uso "Conectarse a partida".
 * Mantiene el estado de la conexión y los datos de la sala, y notifica
 * a las vistas suscritas (Patrón Observer) cada vez que algo cambia.
 *
 * Eventos que notifica: ESPERANDO_CONFIRMACION, ERROR_CONEXION, SOLICITUD_RECHAZADA,
 * EN_SALA, JUGADOR_UNIDO, SOLICITUD_RECIBIDA y SOLICITUD_RESUELTA.
 *
 * @author Equipo 2
 */
public class ModeloCliente implements IModeloCliente {

    /** Vistas suscritas a los cambios del modelo. */
    private final List<IObserver> observadores;

    /** Nombre de usuario del jugador de este cliente (ya definido antes de conectarse). */
    private final String nombreJugador;

    /** Estado actual de la conexión con el servidor. */
    private EstadoConexion estadoConexion;

    /** Jugadores que se encuentran en la sala de espera. */
    private List<Jugador> jugadores;

    /** Jugador anfitrión de la partida. */
    private Jugador anfitrion;

    /** Solicitudes pendientes de respuesta (solo las recibe el anfitrión). */
    private final List<SolicitudEntrante> solicitudesEntrantes;

    /** Motivo por el que se rechazó la última solicitud de conexión. */
    private MotivoRechazo motivoRechazo;

    /** Mensaje de error de la última conexión fallida. */
    private String mensajeError;

    /**
     * @param nombreJugador Nombre de usuario que el jugador ya tiene definido.
     */
    public ModeloCliente(String nombreJugador) {
        this.nombreJugador = nombreJugador;
        this.observadores = new ArrayList<>();
        this.jugadores = new ArrayList<>();
        this.solicitudesEntrantes = new ArrayList<>();
        this.estadoConexion = EstadoConexion.DESCONECTADO;
    }

    @Override
    public void agregarObserver(IObserver observador) {
        observadores.add(observador);
    }

    @Override
    public void quitarObserver(IObserver observador) {
        observadores.remove(observador);
    }

    /**
     * Notifica a todas las vistas suscritas el evento ocurrido.
     */
    private void notificarObservers(String evento) {
        for (IObserver observador : new ArrayList<>(observadores)) {
            observador.actualizar(evento);
        }
    }

    @Override
    public String getNombreJugador() {
        return nombreJugador;
    }

    @Override
    public EstadoConexion getEstadoConexion() {
        return estadoConexion;
    }

    @Override
    public void setEstadoConexion(EstadoConexion estadoConexion) {
        this.estadoConexion = estadoConexion;
        notificarObservers(estadoConexion.name());
    }

    @Override
    public List<Jugador> getJugadores() {
        return jugadores;
    }

    @Override
    public Jugador getAnfitrion() {
        return anfitrion;
    }

    @Override
    public void actualizarSala(List<Jugador> jugadores, Jugador anfitrion) {
        this.jugadores = new ArrayList<>(jugadores);
        this.anfitrion = anfitrion;
        setEstadoConexion(EstadoConexion.EN_SALA);
    }

    @Override
    public void agregarJugador(Jugador jugador) {
        for (Jugador existente : jugadores) {
            if (existente.getIdJugador().equals(jugador.getIdJugador())) {
                return;
            }
        }
        jugadores.add(jugador);
        notificarObservers("JUGADOR_UNIDO");
    }

    @Override
    public List<SolicitudEntrante> getSolicitudesEntrantes() {
        return solicitudesEntrantes;
    }

    @Override
    public void agregarSolicitud(SolicitudEntrante solicitud) {
        solicitudesEntrantes.add(solicitud);
        notificarObservers("SOLICITUD_RECIBIDA");
    }

    @Override
    public void quitarSolicitud(long idSolicitud) {
        solicitudesEntrantes.removeIf(s -> s.getIdSolicitud() == idSolicitud);
        notificarObservers("SOLICITUD_RESUELTA");
    }

    @Override
    public MotivoRechazo getMotivoRechazo() {
        return motivoRechazo;
    }

    @Override
    public void setMotivoRechazo(MotivoRechazo motivoRechazo) {
        this.motivoRechazo = motivoRechazo;
    }

    @Override
    public String getMensajeError() {
        return mensajeError;
    }

    @Override
    public void setMensajeError(String mensajeError) {
        this.mensajeError = mensajeError;
    }

    @Override
    public boolean esAnfitrion() {
        return anfitrion != null && anfitrion.getNombre().equalsIgnoreCase(nombreJugador);
    }
}
