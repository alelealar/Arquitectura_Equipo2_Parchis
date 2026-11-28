package Controlador;

import Dominio.Avatar;
import Dominio.Jugador;
import ENUM.ColorJugador;
import MocksCUConfigurarUsuario.ServidorConfiguracionMock;
import MocksCUConfigurarUsuario.ServidorConfiguracionMock;
import Modelo.ModeloConfiguracionUsuario;
import java.util.Map;
import java.util.Objects;

/**
 * Controlador correspondiente al caso de uso Configurar Usuario.
 *
 * Gestiona las acciones realizadas por el jugador, consulta
 * al servidor simulado y actualiza el modelo de configuración.
 *
 * @author Julian
 */
public class ControladorConfiguracionUsuario {

    /**
     * Modelo que almacena la configuración del jugador local.
     */
    private final ModeloConfiguracionUsuario modelo;

    /**
     * Simulación del servidor de la partida.
     */
    private final ServidorConfiguracionMock servidor;

    /**
     * Constructor del controlador.
     *
     * @param modelo Modelo de configuración del usuario.
     * @param servidor Servidor simulado.
     */
    public ControladorConfiguracionUsuario(ModeloConfiguracionUsuario modelo, ServidorConfiguracionMock servidor) {
        this.modelo = Objects.requireNonNull(modelo);
        this.servidor = Objects.requireNonNull(servidor);
    }

    /**
     * Inicializa la configuración del jugador local,
     * recuperando la información del servidor simulado.
     */
    public void iniciarConfiguracion() {
        if (!verificarEstadoPartida()) {
            return;
        }
        Jugador jugador = servidor.buscarJugador(modelo.getIdJugador());
        if (jugador == null) {
            modelo.establecerError("El jugador no pertenece a la partida.");
            return;
        }
        if (jugador.getNombre() != null && !jugador.getNombre().isBlank()) {
            modelo.establecerNombreUsuario(jugador.getNombre());
        }
        obtenerJugadores();
        obtenerAvataresDisponibles();
        obtenerColoresDisponibles();
        modelo.establecerPreferenciasColor(servidor.obtenerPreferenciasColor(modelo.getIdJugador()));
        Avatar avatarActual = null;
        for (Avatar avatar : modelo.getAvataresDisponibles()) {
            if (Objects.equals(avatar.getImagen(), jugador.getAvatar())) {
                avatarActual = avatar;
                break;
            }
        }
        modelo.establecerAvatar(avatarActual);
    }

    /**
     * Registra el nombre del jugador local.
     *
     * Valida los datos ingresados y solicita al servidor simulado el registro
     * del nombre.
     *
     * @param nombre Nombre ingresado por el usuario.
     */
    public void registrarNombreJugador(String nombre) {
        if (!verificarEstadoPartida()) {
            return;
        }
        if (nombre == null || nombre.isBlank()) {
            modelo.establecerError("Debes ingresar un nombre de usuario.");
            return;
        }
        nombre = nombre.trim();
        try {
            boolean registrado = servidor.registrarNombreJugador(modelo.getIdJugador(), nombre);
            if (!registrado) {
                modelo.establecerError("No se pudo registrar el nombre de usuario.");
                return;
            }
            modelo.establecerNombreUsuario(nombre);
            obtenerJugadores();
            obtenerAvataresDisponibles();
            obtenerColoresDisponibles();
        } catch (IllegalArgumentException e) {
            modelo.establecerError(e.getMessage());
        }
    }

    /**
     * Obtiene los jugadores que pertenecen a la partida.
     */
    public void obtenerJugadores() {
        modelo.establecerJugadores(servidor.obtenerJugadores());
    }

    /**
     * Obtiene los avatares disponibles para el jugador local.
     */
    public void obtenerAvataresDisponibles() {
        modelo.establecerAvataresDisponibles(servidor.obtenerAvataresDisponibles(modelo.getIdJugador()));
    }

    /**
     * Obtiene los colores disponibles para configurar
     * la representación visual del tablero.
     */
    public void obtenerColoresDisponibles() {
        modelo.establecerColoresDisponibles(servidor.obtenerColoresDisponibles());
    }

    /**
     * Valida y establece el avatar seleccionado.
     *
     * Si el identificador es null, el avatar será
     * asignado automáticamente al guardar.
     *
     * @param idAvatar Identificador del avatar seleccionado.
     */
    public void seleccionarAvatar(Integer idAvatar) {
        if (!puedeModificarConfiguracion()) {
            return;
        }
        if (idAvatar == null) {
            modelo.establecerAvatar(null);
            return;
        }
        boolean disponible = servidor.validarAvatar(modelo.getIdJugador(), idAvatar);
        if (!disponible) {
            obtenerAvataresDisponibles();
            modelo.establecerError("El avatar seleccionado no está disponible.");
            return;
        }
        Avatar avatar = modelo.buscarAvatar(idAvatar);
        if (avatar == null) {
            obtenerAvataresDisponibles();
            avatar = modelo.buscarAvatar(idAvatar);
        }
        if (avatar == null) {
            modelo.establecerError("No se encontró el avatar seleccionado.");
            return;
        }
        modelo.establecerAvatar(avatar);
    }    

    /**
     * Asigna una preferencia de color a un jugador objetivo.
     *
     * La preferencia únicamente afecta la representación
     * visual del jugador local.
     *
     * @param idJugadorObjetivo Identificador del jugador.
     * @param color Color que desea asignarle.
     */
    public void asignarColor(Long idJugadorObjetivo, ColorJugador color) {
        if (!puedeModificarConfiguracion()) {
            return;
        }
        if (modelo.buscarJugador(idJugadorObjetivo) == null) {
            modelo.establecerError("El jugador seleccionado no existe.");
            return;
        }
        if (color == null) {
            modelo.eliminarPreferenciaColor(idJugadorObjetivo);
            return;
        }
        if (modelo.estaColorOcupado(idJugadorObjetivo, color)) {
            modelo.establecerError("El color ya está asignado a otro jugador.");
            return;
        }
        boolean asignado = modelo.asignarColor(idJugadorObjetivo, color);
        if (!asignado) {
            modelo.establecerError("No fue posible asignar el color.");
        }
    }

    /**
     * Elimina una preferencia de color.
     *
     * @param idJugadorObjetivo Identificador del jugador.
     */
    public void eliminarPreferenciaColor(Long idJugadorObjetivo) {
        if (!puedeModificarConfiguracion()) {
            return;
        }
        modelo.eliminarPreferenciaColor(idJugadorObjetivo);
    }

    /**
     * Obtiene las preferencias de colores seleccionadas
     * por el jugador local.
     *
     * @return Mapa de jugadores objetivo y colores.
     */
    public Map<Long, ColorJugador> obtenerPreferenciasColor() {
        return modelo.getPreferenciasColor();
    }

    /**
     * Valida y guarda la configuración del jugador local.
     *
     * El servidor simulado completa el avatar y los colores
     * que no fueron seleccionados manualmente.
     */
    public void guardarConfiguracion() {
        if (!puedeModificarConfiguracion()) {
            return;
        }
        if (!modelo.validarDatos()) {
            modelo.establecerError("Los datos de configuración no son válidos.");
            return;
        }
        Long idJugador = modelo.getIdJugador();
        Integer idAvatar = modelo.getIdAvatarSeleccionado();
        Map<Long, ColorJugador> preferencias = modelo.getPreferenciasColor();
        boolean guardado = servidor.guardarConfiguracion(idJugador, idAvatar, preferencias);
        if (!guardado) {
            verificarEstadoPartida();
            obtenerAvataresDisponibles();
            modelo.establecerError("No fue posible guardar la configuración.");
            return;
        }
        Jugador jugador = servidor.buscarJugador(idJugador);
        if (jugador == null) {
            modelo.establecerError("La configuración se guardó, pero no pudo recuperarse.");
            return;
        }
        obtenerJugadores();
        obtenerAvataresDisponibles();
        Avatar avatarDefinitivo = null;
        for (Avatar avatar : modelo.getAvataresDisponibles()) {
            if (Objects.equals(avatar.getImagen(), jugador.getAvatar())) {
                avatarDefinitivo = avatar;
                break;
            }
        }
        Map<Long, ColorJugador> preferenciasDefinitivas = servidor.obtenerPreferenciasColor(idJugador);
        modelo.aplicarResultado(avatarDefinitivo, preferenciasDefinitivas);
    }

    /**
     * Verifica si la partida permite configurar al usuario.
     *
     * @return true si la partida se encuentra en espera.
     */
    public boolean verificarEstadoPartida() {
        boolean permitida = servidor.puedeConfigurarUsuario();
        if (modelo.isConfiguracionPermitida() != permitida) {
            modelo.establecerConfiguracionPermitida( permitida);
        }
        if (!permitida) {
            modelo.establecerError( "La partida ya no permite modificar la configuración del usuario.");
        }
        return permitida;
    }

    /**
     * Verifica que el jugador pueda modificar su configuración
     * y que haya registrado previamente su nombre.
     *
     * @return true si puede realizar modificaciones.
     */
    private boolean puedeModificarConfiguracion() {
        if (!verificarEstadoPartida()) {
            return false;
        }
        if (!modelo.isNombreRegistrado()) {
            modelo.establecerError("Primero debes registrar tu nombre.");
            return false;
        }
        return true;
    }

    /**
     * Limpia las selecciones pendientes del jugador.
     *
     * No modifica la configuración almacenada en el servidor
     * hasta que se realice un nuevo guardado.
     */
    public void limpiarConfiguracion() {
        if (!puedeModificarConfiguracion()) {
            return;
        }
        modelo.limpiar();
    }
}