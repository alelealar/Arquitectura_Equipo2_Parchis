package PruebasDominio;

import com.eq2.parchis.servidor.dominio.*;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TableroTest {

    private Tablero tablero;
    private Jugador jugador1;
    private Jugador jugador2;

    @BeforeEach
    public void setUp() {
        ConfiguracionPartida configuracion = new ConfiguracionPartida(4, 4, 5, 5);
        tablero = new Tablero(configuracion);
        jugador1 = new Jugador(1L, "Jugador 1", ColorJugador.ROJO, "avatar1");
        jugador2 = new Jugador(2L, "Jugador 2", ColorJugador.AZUL, "avatar2");
        jugador1.crearFichas(4);
        jugador2.crearFichas(4);
    }

    /**
     * Coloca una ficha en una casilla específica
     * para preparar los escenarios de prueba.
     */
    private void colocarFicha(Ficha ficha, Casilla casilla, int pasosDados) {
        ficha.setEstadoFicha(EstadoFicha.EN_TABLERO);
        ficha.setPasosDados(pasosDados);
        ficha.setCasillaActual(casilla);
        casilla.getFichas().add(ficha);
    }

    /**
     * Verifica que una ficha no pueda avanzar
     * cuando existe una barrera en su trayectoria.
     */
    @Test
    public void testBloqueoPorBarrera() {
        Ficha ficha = jugador1.getFichas().get(0);
        Ficha rival1 = jugador2.getFichas().get(0);
        Ficha rival2 = jugador2.getFichas().get(1);
        Casilla origen = tablero.getCasillas().get(0);
        Casilla casillaBarrera = tablero.getCasillas().get(2);
        colocarFicha(ficha, origen, 0);
        colocarFicha(rival1, casillaBarrera, 2);
        colocarFicha(rival2, casillaBarrera, 2);
        casillaBarrera.setHayBarrera(true);
        assertTrue(casillaBarrera.isHayBarrera());

        // La ficha intenta avanzar cuatro posiciones.
        boolean movimientoPermitido = tablero.verificarTrayectoriaLibre(ficha, 4);
        assertFalse(movimientoPermitido);
        tablero.procesarAvance(ficha, 4);

        // La ficha debe permanecer en su posición original.
        assertEquals(origen, ficha.getCasillaActual());
        assertEquals(0, ficha.getPasosDados());
        assertTrue(origen.getFichas().contains(ficha));
    }

    /**
     * Verifica que una ficha rebote cuando
     * el movimiento supera la distancia hasta la meta.
     */
    @Test
    public void testReboteEnMeta() {
        Ficha ficha = jugador1.getFichas().get(0);
        ficha.setEstadoFicha(EstadoFicha.EN_PASILLO);
        ficha.setPasosDados(5);

        // Está en la posición 5 y avanza 4.
        // Llega a 7 y retrocede 2 posiciones.
        tablero.aplicarMovimientoConRebote(ficha, 4);
        assertEquals(EstadoFicha.EN_PASILLO, ficha.getEstado());
        assertEquals(5, ficha.getPasosDados());
    }

    /**
     * Verifica que una ficha llegue a la meta
     * cuando obtiene la cantidad exacta de pasos.
     */
    @Test
    public void testLlegadaAMeta() {
        Ficha ficha = jugador1.getFichas().get(0);
        ficha.setEstadoFicha(EstadoFicha.EN_PASILLO);
        ficha.setPasosDados(5);

        // Está en la posición 5 y necesita 2 pasos.
        tablero.aplicarMovimientoConRebote(ficha, 2);
        assertEquals(EstadoFicha.EN_META, ficha.getEstado());
        assertNotNull(ficha.getCasillaActual());
        assertInstanceOf(CasillaMeta.class, ficha.getCasillaActual());
        CasillaMeta meta = (CasillaMeta) ficha.getCasillaActual();
        assertEquals(jugador1.getColor(), meta.getColorAsociado());
    }
}