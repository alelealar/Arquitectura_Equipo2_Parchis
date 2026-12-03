package PruebasDominio;

import DatosNecesariosPruebaDado.DadoFijo;
import com.eq2.parchis.servidor.dominio.*;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.comunes.enums.EstadoPartida;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
public class PartidaTest {

    public PartidaTest() {}

    private Jugador jugador1;
    private Jugador jugador2;
    private ConfiguracionPartida configuracion;
    private Partida partida;

    @BeforeEach
    public void setUp() {
        jugador1 = new Jugador(1L, "Jugador 1", ColorJugador.ROJO, "avatar1");
        jugador2 = new Jugador(2L, "Jugador 2", ColorJugador.AZUL, "avatar2");
        configuracion = new ConfiguracionPartida(4, 4, 5, 5);
    }

    /**
     * Crea una partida con una secuencia controlada
     * de resultados del dado.
     */
    private void crearPartida(int... valoresDado) {
        partida = new Partida(1L, List.of(jugador1, jugador2), configuracion, new DadoFijo(valoresDado)
        );
    }

    /**
     * Coloca una ficha en una posición específica del tablero
     * para preparar un escenario de prueba.
     */
    private void colocarFicha(Ficha ficha, Casilla casilla, int pasosDados) {

        ficha.setEstadoFicha(EstadoFicha.EN_TABLERO);
        ficha.setPasosDados(pasosDados);
        ficha.setCasillaActual(casilla);

        casilla.getFichas().add(ficha);
    }

    /**
     * Verifica que la partida inicie correctamente.
     */
    @Test
    public void testIniciarPartida() {
        crearPartida(5);
        assertEquals(EstadoPartida.EN_ESPERA, partida.getEstadoPartida());
        partida.iniciarPartida();
        assertEquals(EstadoPartida.EN_CURSO, partida.getEstadoPartida());
        assertNotNull(partida.getTurnoActual());
        assertEquals(jugador1, partida.getTurnoActual().getJugadorActual());
        assertEquals(4, jugador1.getFichas().size());
        assertEquals(4, jugador2.getFichas().size());
        for (Ficha ficha : jugador1.getFichas()) {
            assertEquals(EstadoFicha.EN_BASE, ficha.getEstado());
        }
        for (Ficha ficha : jugador2.getFichas()) {
            assertEquals(EstadoFicha.EN_BASE, ficha.getEstado());
        }
    }

    /**
     * Verifica que una ficha pueda salir de la base
     * cuando el jugador obtiene un cinco.
     */
    @Test
    public void testSalidaConCinco() {
        crearPartida(5);
        partida.iniciarPartida();
        Ficha ficha = jugador1.getFichas().get(0);
        assertEquals(EstadoFicha.EN_BASE, ficha.getEstado());
        partida.lanzarDado();
        assertEquals(5, partida.getResultadoDado());
        partida.incorporarFichaATablero(ficha.getIdFicha());
        assertEquals(EstadoFicha.EN_TABLERO, ficha.getEstado());
        assertNotNull(ficha.getCasillaActual());
        Casilla salida = partida.getTablero().getCasillaSalidaJugador(jugador1);
        assertEquals(salida, ficha.getCasillaActual());
        assertTrue(salida.getFichas().contains(ficha));
    }

    /**
     * Verifica que al obtener tres seises consecutivos
     * la última ficha movida regrese a la base
     * y el turno pase al siguiente jugador.
     */
    @Test
    public void testTresSeisesConsecutivos() {
        crearPartida(6, 6, 6);
        partida.iniciarPartida();
        Ficha ficha = jugador1.getFichas().get(0);
        Casilla salida = partida.getTablero().getCasillaSalidaJugador(jugador1);
        colocarFicha(ficha, salida, 0);

        // Primer seis.
        partida.lanzarDado();
        assertEquals(6, partida.getResultadoDado());
        partida.solicitarMovimiento(ficha.getIdFicha().intValue());
        assertEquals(6, ficha.getPasosDados());

        // Segundo seis.
        partida.lanzarDado();
        assertEquals(6, partida.getResultadoDado());
        partida.solicitarMovimiento(ficha.getIdFicha().intValue());
        assertEquals(12, ficha.getPasosDados());
        Casilla casillaAntesPenalizacion = ficha.getCasillaActual();

        // Tercer seis: se aplica la penalización.
        partida.lanzarDado();
        assertEquals(EstadoFicha.EN_BASE, ficha.getEstado());
        assertEquals(0, ficha.getPasosDados());
        assertNull(ficha.getCasillaActual());
        assertFalse(casillaAntesPenalizacion.getFichas().contains(ficha));
        assertEquals(jugador2, partida.getTurnoActual().getJugadorActual());

        assertEquals(1, partida.getTurnoActual().getLanzamientosPendientes());

        assertTrue(partida.getTurnoActual().getMovimientosPendientes().isEmpty());
    }

    /**
     * Verifica que al caer sobre una ficha rival
     * en una casilla normal, esta regrese a su base.
     */
    @Test
    public void testCapturaFichaRival() {
        crearPartida(3);
        partida.iniciarPartida();
        Tablero tablero = partida.getTablero();
        Ficha atacante = jugador1.getFichas().get(0);
        Ficha rival = jugador2.getFichas().get(0);
        List<Casilla> casillas = tablero.getCasillas();

        // Buscar una casilla normal donde realizar la captura.
        Casilla destino = casillas.stream()
                .filter(c -> c instanceof CasillaNormal)
                .findFirst()
                .orElseThrow();

        int indiceDestino = casillas.indexOf(destino);
        int indiceOrigen = Math.floorMod(indiceDestino - 3, casillas.size());
        Casilla origen = casillas.get(indiceOrigen);
        colocarFicha(atacante, origen, 10);
        colocarFicha(rival, destino, 10);
        partida.lanzarDado();
        assertEquals(3, partida.getResultadoDado());
        partida.solicitarMovimiento(atacante.getIdFicha().intValue());
        assertEquals(EstadoFicha.EN_BASE, rival.getEstado());
        assertEquals(0, rival.getPasosDados());
        assertNull(rival.getCasillaActual());
        assertFalse(destino.getFichas().contains(rival));
        assertEquals(EstadoFicha.EN_TABLERO, atacante.getEstado());
    }
}
