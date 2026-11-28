package Modelo;

import Dominio.Avatar;
import Dominio.Jugador;
import ENUM.ColorJugador;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Representa el modelo del caso de uso Configurar Usuario.
 *
 * Almacena la información de configuración del jugador local
 * y notifica a sus observadores cuando se producen cambios.
 *
 * @author Julian
 */
public class ModeloConfiguracionUsuario {
    private final Long idJugador;
    private String nombreUsuario;
    private Avatar avatarSeleccionado;
    private List<Jugador> jugadores;
    private List<Avatar> avataresDisponibles;
    private List<ColorJugador> coloresDisponibles;
    private Map<Long, ColorJugador> preferenciasColor;
    private boolean nombreRegistrado;
    private boolean configuracionGuardada;
    private boolean configuracionPermitida;
    private String mensaje;
    private final List<IObserver> observadores;

    /**
     * Constructor del modelo de configuración.
     *
     * @param idJugador Identificador del jugador local.
     */
    public ModeloConfiguracionUsuario(Long idJugador) {
        this.idJugador = Objects.requireNonNull(idJugador);
        this.jugadores = new ArrayList<>();
        this.avataresDisponibles = new ArrayList<>();
        this.coloresDisponibles = new ArrayList<>();
        this.preferenciasColor = new HashMap<>();
        this.observadores = new ArrayList<>();
        this.nombreRegistrado = false;
        this.configuracionGuardada = false;
        this.configuracionPermitida = true;
        this.mensaje = "";
    }

    /**
     * Establece el nombre registrado del jugador.
     *
     * @param nombre Nombre del jugador.
     */
    public void establecerNombreUsuario(String nombre) {
        this.nombreUsuario = nombre;
        this.nombreRegistrado = true;
        notificarObservers("NOMBRE_REGISTRADO");
    }

    /**
     * Establece los jugadores de la partida.
     *
     * @param jugadores Jugadores obtenidos del servidor.
     */
    public void establecerJugadores(List<Jugador> jugadores) {
        this.jugadores = new ArrayList<>(jugadores);
        notificarObservers("JUGADORES_ACTUALIZADOS");
    }

    /**
     * Busca un jugador dentro de la lista local.
     *
     * @param idJugador Identificador del jugador.
     * @return Jugador encontrado o null si no existe.
     */
    public Jugador buscarJugador(Long idJugador) {
        for (Jugador jugador : jugadores) {
            if (Objects.equals( jugador.getIdJugador(), idJugador)) {
                return jugador;
            }
        }
        return null;
    }

    /**
     * Establece los avatares disponibles.
     *
     * @param avatares Avatares obtenidos del servidor.
     */
    public void establecerAvataresDisponibles(List<Avatar> avatares) {
        this.avataresDisponibles = new ArrayList<>(avatares);
        notificarObservers("AVATARES_DISPONIBLES");
    }

    /**
     * Busca un avatar dentro del catálogo disponible.
     *
     * @param idAvatar Identificador del avatar.
     * @return Avatar encontrado o null si no existe.
     */
    public Avatar buscarAvatar(int idAvatar) {
        for (Avatar avatar : avataresDisponibles) {
            if (avatar.getIdAvatar() == idAvatar) {
                return avatar;
            }
        }
        return null;
    }

    /**
     * Establece el avatar seleccionado por el jugador.
     *
     * @param avatar Avatar seleccionado o null.
     */
    public void establecerAvatar(Avatar avatar) {
        this.avatarSeleccionado = avatar;
        this.configuracionGuardada = false;
        notificarObservers("AVATAR_SELECCIONADO");
    }

    /**
     * Establece los colores disponibles.
     *
     * @param colores Colores obtenidos del servidor.
     */
    public void establecerColoresDisponibles(List<ColorJugador> colores) {
        this.coloresDisponibles = new ArrayList<>(colores);
        notificarObservers("COLORES_DISPONIBLES");
    }

    /**
     * Verifica si un color ya está asignado a otro
     * jugador dentro de la configuración visual local.
     *
     * @param idJugadorObjetivo Jugador que se configura.
     * @param color Color que se desea seleccionar.
     * @return true si el color está ocupado.
     */
    public boolean estaColorOcupado(Long idJugadorObjetivo, ColorJugador color) {
        for (Map.Entry<Long, ColorJugador> entrada : preferenciasColor.entrySet()) {
            if (!Objects.equals(entrada.getKey(), idJugadorObjetivo) && entrada.getValue() == color) {
                return true;
            }
        }
        return false;
    }

    /**
     * Asigna una preferencia de color a un jugador.
     *
     * Esta operación no modifica el color real del jugador.
     *
     * @param idJugadorObjetivo Jugador objetivo.
     * @param color Color deseado.
     * @return true si se asignó correctamente.
     */
    public boolean asignarColor(Long idJugadorObjetivo, ColorJugador color) {
        if (buscarJugador(idJugadorObjetivo) == null
                || color == null
                || !coloresDisponibles.contains(color)
                || estaColorOcupado(idJugadorObjetivo, color)) {
            return false;
        }
        preferenciasColor.put(idJugadorObjetivo, color);
        this.configuracionGuardada = false;
        notificarObservers("COLOR_ASIGNADO");
        return true;
    }

    /**
     * Elimina la preferencia de color de un jugador.
     *
     * @param idJugadorObjetivo Jugador objetivo.
     */
    public void eliminarPreferenciaColor(Long idJugadorObjetivo) {
        if (preferenciasColor.remove(idJugadorObjetivo) != null) {
            this.configuracionGuardada = false;
            notificarObservers("PREFERENCIA_ELIMINADA");
        }
    }

    /**
     * Establece las preferencias recuperadas del servidor.
     *
     * @param preferencias Preferencias del jugador local.
     */
    public void establecerPreferenciasColor(Map<Long, ColorJugador> preferencias) {
        this.preferenciasColor = new HashMap<>(preferencias);
        this.configuracionGuardada = false;
        notificarObservers("PREFERENCIAS_ACTUALIZADAS");
    }

    /**
     * Obtiene los colores que pueden asignarse a un jugador
     * sin repetir los colores de los demás jugadores.
     *
     * @param idJugadorObjetivo Jugador que se configura.
     * @return Lista de colores disponibles.
     */
    public List<ColorJugador> obtenerColoresParaJugador(Long idJugadorObjetivo) {
        List<ColorJugador> disponibles = new ArrayList<>();
        for (ColorJugador color : coloresDisponibles) {
            if (!estaColorOcupado(idJugadorObjetivo, color)) {
                disponibles.add(color);
            }
        }
        return disponibles;
    }

    /**
     * Valida los datos de configuración almacenados.
     *
     * El avatar y las preferencias de colores son opcionales.
     *
     * @return true si los datos son válidos.
     */
    public boolean validarDatos() {
        if (!configuracionPermitida || !nombreRegistrado || nombreUsuario == null || nombreUsuario.isBlank()) {
            return false;
        }
        if (avatarSeleccionado != null && buscarAvatar(avatarSeleccionado.getIdAvatar()) == null) {
            return false;
        }
        Set<ColorJugador> coloresUtilizados = new HashSet<>();
        for (Map.Entry<Long, ColorJugador> entrada : preferenciasColor.entrySet()) {
            if (buscarJugador(entrada.getKey()) == null
                    || entrada.getValue() == null
                    || !coloresDisponibles.contains(entrada.getValue())
                    || !coloresUtilizados.add(entrada.getValue())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Aplica la configuración definitiva obtenida
     * después de guardar correctamente en el servidor.
     *
     * @param avatar Avatar definitivo.
     * @param preferencias Preferencias definitivas.
     */
    public void aplicarResultado(Avatar avatar, Map<Long, ColorJugador> preferencias) {
        this.avatarSeleccionado = avatar;
        this.preferenciasColor = new HashMap<>(preferencias);
        this.configuracionGuardada = true;

        this.mensaje = "Configuración guardada correctamente.";
        notificarObservers("CONFIGURACION_GUARDADA");
    }

    /**
     * Establece si la partida permite modificar
     * la configuración del usuario.
     *
     * @param permitida true si se permite configurar.
     */
    public void establecerConfiguracionPermitida(boolean permitida) {
        this.configuracionPermitida = permitida;
        notificarObservers("ESTADO_CONFIGURACION");
    }

    /**
     * Notifica un error producido durante la configuración.
     *
     * @param mensaje Descripción del error.
     */
    public void establecerError(String mensaje) {
        this.mensaje = mensaje;
        notificarObservers("ERROR_CONFIGURACION");
    }

    /**
     * Limpia las selecciones visuales pendientes.
     *
     * No elimina el nombre registrado del jugador.
     */
    public void limpiar() {
        this.avatarSeleccionado = null;
        this.preferenciasColor.clear();
        this.configuracionGuardada = false;
        this.mensaje = "";
        notificarObservers("CONFIGURACION_LIMPIADA");
    }

    /**
     * Registra un observador del modelo.
     *
     * @param observador Observador que desea suscribirse.
     */
    public void agregarObservador(IObserver observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    /**
     * Elimina un observador del modelo.
     *
     * @param observador Observador que desea eliminarse.
     */
    public void eliminarObservador(IObserver observador) {
        observadores.remove(observador);
    }

    /**
     * Notifica a los observadores sobre un cambio.
     *
     * @param evento Identificador del cambio producido.
     */
    private void notificarObservers(String evento) {
        for (IObserver observador : new ArrayList<>(observadores)) {
            observador.actualizar(evento);
        }
    }

    public Long getIdJugador() {
        return idJugador;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public Avatar getAvatarSeleccionado() {
        return avatarSeleccionado;
    }
    
    public Integer getIdAvatarSeleccionado() {
        if (avatarSeleccionado == null) {
            return null;
        }
        return avatarSeleccionado.getIdAvatar();
    }

    public List<Jugador> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    public List<Avatar> getAvataresDisponibles() {
        return new ArrayList<>(avataresDisponibles);
    }

    public List<ColorJugador> getColoresDisponibles() {
        return new ArrayList<>(coloresDisponibles);
    }

    public Map<Long, ColorJugador> getPreferenciasColor() {
        return new HashMap<>(preferenciasColor);
    }

    public boolean isNombreRegistrado() {
        return nombreRegistrado;
    }

    public boolean isConfiguracionGuardada() {
        return configuracionGuardada;
    }

    public boolean isConfiguracionPermitida() {
        return configuracionPermitida;
    }

    public String getMensaje() {
        return mensaje;
    }
}