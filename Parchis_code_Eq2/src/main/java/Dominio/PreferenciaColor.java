
package Dominio;

import ENUM.ColorJugador;

/**
 *
 * @author Julian
 */
public class PreferenciaColor {
    private Jugador jugadorOrigen;
    private Jugador jugadorObjetivo;
    private ColorJugador colorDeseado;

    /**
     * Constructor por defecto.
     */
    public PreferenciaColor() {
    }

    /**
     * Constructor completo de la preferencia.
     *
     * @param jugadorOrigen Jugador que establece la preferencia.
     * @param jugadorObjetivo Jugador al que se le asigna la preferencia.
     * @param colorDeseado Color seleccionado.
     */
    public PreferenciaColor(Jugador jugadorOrigen,
            Jugador jugadorObjetivo, ColorJugador colorDeseado) {

        this.jugadorOrigen = jugadorOrigen;
        this.jugadorObjetivo = jugadorObjetivo;
        this.colorDeseado = colorDeseado;
    }

    /**
     * Obtiene el jugador que establece la preferencia.
     *
     * @return Jugador origen.
     */
    public Jugador getJugadorOrigen() {
        return jugadorOrigen;
    }

    /**
     * Establece el jugador origen.
     *
     * @param jugadorOrigen Jugador que establece la preferencia.
     */
    public void setJugadorOrigen(Jugador jugadorOrigen) {
        this.jugadorOrigen = jugadorOrigen;
    }

    /**
     * Obtiene el jugador objetivo de la preferencia.
     *
     * @return Jugador objetivo.
     */
    public Jugador getJugadorObjetivo() {
        return jugadorObjetivo;
    }

    /**
     * Establece el jugador objetivo.
     *
     * @param jugadorObjetivo Jugador objetivo.
     */
    public void setJugadorObjetivo(Jugador jugadorObjetivo) {
        this.jugadorObjetivo = jugadorObjetivo;
    }

    /**
     * Obtiene el color seleccionado.
     *
     * @return Color deseado.
     */
    public ColorJugador getColorDeseado() {
        return colorDeseado;
    }

    /**
     * Establece el color deseado.
     *
     * @param colorDeseado Color seleccionado.
     */
    public void setColorDeseado(ColorJugador colorDeseado) {
        this.colorDeseado = colorDeseado;
    }
}
