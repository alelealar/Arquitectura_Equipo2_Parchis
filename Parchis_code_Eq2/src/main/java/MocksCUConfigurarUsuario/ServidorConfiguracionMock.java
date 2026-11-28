
package MocksCUConfigurarUsuario;

import Dominio.Avatar;
import Dominio.CatalogoAvatares;
import Dominio.Jugador;
import Dominio.Partida;
import Dominio.PreferenciaColor;
import ENUM.ColorJugador;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 *
 * @author Julian
 */
public class ServidorConfiguracionMock {
    private final Partida partida;
    private final CatalogoAvatares catalogo;

    /**
     * Constructor del servidor simulado.
     *
     * @param partida Partida sobre la que se trabajará.
     */
    public ServidorConfiguracionMock(Partida partida) {
        this.partida = Objects.requireNonNull(partida);
        this.catalogo = new CatalogoAvatares();
    }

    /**
     * Registra el nombre del jugador.
     *
     * @param idJugador Identificador del jugador.
     * @param nombre Nombre que desea registrar.
     * @return true si se registró correctamente.
     */
    public boolean registrarNombreJugador(Long idJugador, String nombre) {
        if (partida.estaNombreOcupado(nombre, idJugador)) {
            throw new IllegalArgumentException("El nombre de usuario ya está ocupado.");
        }
        return partida.registrarNombreJugador(idJugador, nombre);
    }

    /**
     * Obtiene los jugadores de la partida.
     *
     * @return Lista de jugadores.
     */
    public List<Jugador> obtenerJugadores() {
        List<Jugador> jugadores = new ArrayList<>();
        for (Jugador jugador : partida.getOrdenJugadores()) {
            jugadores.add(new Jugador(
                    jugador.getIdJugador(),
                    jugador.getNombre(),
                    jugador.getColor(),
                    jugador.getAvatar()));
        }
        return jugadores;
    }

    /**
     * Busca un jugador mediante su identificador.
     *
     * @param idJugador Identificador del jugador.
     * @return Copia del jugador o null si no existe.
     */
    public Jugador buscarJugador(Long idJugador) {
        Jugador jugador = partida.buscarJugador(idJugador);
        if (jugador == null) {
            return null;
        }
        return new Jugador(
                jugador.getIdJugador(),
                jugador.getNombre(),
                jugador.getColor(),
                jugador.getAvatar());
    }

    /**
     * Obtiene los avatares disponibles para un jugador.
     *
     * @param idJugador Identificador del jugador.
     * @return Lista de avatares disponibles.
     */
    public List<Avatar> obtenerAvataresDisponibles(Long idJugador) {
        return catalogo.obtenerAvataresDisponibles(partida, idJugador);
    }

    /**
     * Obtiene todos los colores que pueden utilizarse para configurar la
     * representación visual.
     *
     * @return Lista de colores disponibles.
     */
    public List<ColorJugador> obtenerColoresDisponibles() {
        return new ArrayList<>(Arrays.asList(ColorJugador.values()));
    }

    /**
     * Obtiene exclusivamente las preferencias del jugador que está configurando
     * su representación visual.
     *
     * @param idJugador Identificador del jugador origen.
     * @return Mapa de jugadores objetivo y colores.
     */
    public Map<Long, ColorJugador> obtenerPreferenciasColor(Long idJugador) {
        Map<Long, ColorJugador> resultado = new HashMap<>();
        for (PreferenciaColor preferencia : partida.obtenerPreferenciasColor(idJugador)) {
            resultado.put(preferencia.getJugadorObjetivo().getIdJugador(), preferencia.getColorDeseado());
        }
        return resultado;
    }

    /**
     * Verifica si el avatar seleccionado existe y no está ocupado por otro
     * jugador.
     *
     * @param idJugador Identificador del jugador.
     * @param idAvatar Identificador del avatar.
     * @return true si el avatar es válido.
     */
    public boolean validarAvatar(Long idJugador, Integer idAvatar) {
        if (partida.buscarJugador(idJugador) == null) {
            return false;
        }
        if (idAvatar == null) {
            return true;
        }
        Avatar avatar = catalogo.buscarAvatar(idAvatar);
        if (avatar == null) {
            return false;
        }
        return !partida.estaAvatarOcupado(avatar, idJugador);
    }

    /**
     * Valida las preferencias de colores seleccionadas.
     *
     * Los colores no pueden repetirse dentro de la configuración visual de un
     * mismo jugador.
     *
     * @param preferencias Preferencias seleccionadas.
     * @return true si las preferencias son válidas.
     */
    public boolean validarColores(Map<Long, ColorJugador> preferencias) {
        if (preferencias == null) {
            return false;
        }
        Set<ColorJugador> coloresUtilizados = new HashSet<>();
        for (Map.Entry<Long, ColorJugador> entrada : preferencias.entrySet()) {
            Long idObjetivo = entrada.getKey();
            ColorJugador color = entrada.getValue();
            if (partida.buscarJugador(idObjetivo) == null
                    || color == null) {
                return false;
            }
            if (!coloresUtilizados.add(color)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Completa la selección del avatar cuando el jugador no seleccionó uno
     * manualmente.
     *
     * @param idJugador Identificador del jugador.
     * @param idAvatar Avatar seleccionado o null.
     * @return Avatar seleccionado o asignado automáticamente.
     */
    private Avatar completarAvatar(Long idJugador, Integer idAvatar) {
        if (idAvatar != null) {
            return catalogo.buscarAvatar(idAvatar);
        }
        List<Avatar> disponibles = obtenerAvataresDisponibles(idJugador);
        Jugador jugador = partida.buscarJugador(idJugador);
        for (Avatar avatar : disponibles) {
            if (Objects.equals(avatar.getImagen(), jugador.getAvatar())) {
                return avatar;
            }
        }
        if (disponibles.isEmpty()) {
            return null;
        }
        return disponibles.get(0);
    }

    /**
     * Completa las preferencias de colores omitidas.
     *
     * @param preferencias Preferencias seleccionadas.
     * @return Configuración completa de colores.
     */
    private Map<Long, ColorJugador> completarColores(Map<Long, ColorJugador> preferencias) {
        Map<Long, ColorJugador> resultado = new HashMap<>(preferencias);
        List<ColorJugador> coloresDisponibles = obtenerColoresDisponibles();
        coloresDisponibles.removeAll(resultado.values());
        for (Jugador jugador : partida.getOrdenJugadores()) {
            Long idObjetivo = jugador.getIdJugador();
            if (!resultado.containsKey(idObjetivo)) {
                if (coloresDisponibles.isEmpty()) {
                    return null;
                }
                ColorJugador color = coloresDisponibles.remove(0);
                resultado.put(idObjetivo, color);
            }
        }
        return resultado;
    }

    /**
     * Guarda la configuración completa de un jugador.
     *
     * Valida las selecciones, completa los datos omitidos y almacena las
     * preferencias de manera independiente.
     *
     * @param idJugador Identificador del jugador origen.
     * @param idAvatar Avatar seleccionado o null.
     * @param preferencias Preferencias de colores.
     * @return true si se guardó correctamente.
     */
    public boolean guardarConfiguracion(Long idJugador, Integer idAvatar, Map<Long, ColorJugador> preferencias) {
        if (!partida.puedeConfigurarUsuario()) {
            return false;
        }
        Jugador jugador = partida.buscarJugador(idJugador);
        if (jugador == null) {
            return false;
        }
        if (jugador.getNombre() == null || jugador.getNombre().isBlank()) {
            return false;
        }
        if (!validarAvatar(idJugador, idAvatar)) {
            return false;
        }
        if (!validarColores(preferencias)) {
            return false;
        }
        Avatar avatar = completarAvatar( idJugador, idAvatar);
        Map<Long, ColorJugador> coloresCompletos = completarColores(preferencias);
        if (avatar == null || coloresCompletos == null) {
            return false;
        }
        List<PreferenciaColor> nuevasPreferencias = new ArrayList<>();
        for (Map.Entry<Long, ColorJugador> entrada: coloresCompletos.entrySet()) {
            Jugador jugadorObjetivo = partida.buscarJugador(entrada.getKey());
            PreferenciaColor preferencia = new PreferenciaColor(jugador, jugadorObjetivo, entrada.getValue());
            nuevasPreferencias.add(preferencia);
        }
        boolean guardado = partida.reemplazarPreferenciasColor(idJugador, nuevasPreferencias);
        if (!guardado) {
            return false;
        }
        jugador.setAvatar(avatar.getImagen());
        return true;
    }

    /**
     * Verifica si la partida permite configurar al usuario.
     *
     * @return true si la partida se encuentra en espera.
     */
    public boolean puedeConfigurarUsuario() {
        return partida.puedeConfigurarUsuario();
    }
}
