
package Dominio;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author Julian
 */
public class CatalogoAvatares {
    private final List<Avatar> avatares;

    /**
     * Constructor que inicializa y precarga
     * el catálogo de avatares.
     */
    public CatalogoAvatares() {
        this.avatares = new ArrayList<>();
        cargarAvatares();
    }

    /**
     * Precarga los avatares disponibles en el sistema.
     */
    private void cargarAvatares() {

        for (int i = 1; i <= 8; i++) {
            avatares.add(new Avatar(
                    i, "/avatares/avatar" + i + ".png"));
        }
    }

    /**
     * Busca un avatar mediante su identificador.
     *
     * @param idAvatar Identificador del avatar.
     * @return Avatar encontrado o null si no existe.
     */
    public Avatar buscarAvatar(int idAvatar) {

        for (Avatar avatar : avatares) {

            if (avatar.getIdAvatar() == idAvatar) {
                return avatar;
            }
        }

        return null;
    }

    /**
     * Obtiene los avatares que no han sido seleccionados
     * por otros jugadores de la partida.
     *
     * @param partida Partida actual.
     * @param idJugador Identificador del jugador que configura.
     * @return Lista de avatares disponibles.
     */
    public List<Avatar> obtenerAvataresDisponibles(
            Partida partida, Long idJugador) {

        List<Avatar> disponibles = new ArrayList<>();

        for (Avatar avatar : avatares) {

            boolean ocupado = false;

            for (Jugador jugador : partida.getOrdenJugadores()) {

                if (!Objects.equals(
                        jugador.getIdJugador(), idJugador)
                        && Objects.equals(
                                jugador.getAvatar(),
                                avatar.getImagen())) {

                    ocupado = true;
                    break;
                }
            }

            if (!ocupado) {
                disponibles.add(avatar);
            }
        }

        return disponibles;
    }

    /**
     * Obtiene todos los avatares del catálogo.
     *
     * @return Lista de avatares registrados.
     */
    public List<Avatar> getAvatares() {
        return new ArrayList<>(avatares);
    }
}
