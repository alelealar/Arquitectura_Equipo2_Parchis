package PruebasGestores;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.FichaDTO;

import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;

import Dado.DadoFijo;

import com.eq2.parchis.servidor.dominio.ConfiguracionPartida;
import com.eq2.parchis.servidor.dominio.Ficha;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;

import com.eq2.parchis.servidor.gestores.GestorDado;
import com.eq2.parchis.servidor.gestores.IGestorDado;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GestorDadoTest {

    private IGestorDado gestorDado;
    private Jugador jugador1;
    private Jugador jugador2;

    @BeforeEach
    void prepararPrueba() {
        gestorDado = new GestorDado();
        jugador1 = new Jugador(
                101L,
                "Oliver",
                ColorJugador.ROJO,
                null
        );
        jugador2 = new Jugador(
                102L,
                "Vale",
                ColorJugador.AZUL,
                null
        );
    }

    private Partida crearPartida(int... valoresDado) {
        Partida partida = new Partida(
                1L,
                List.of(jugador1, jugador2),
                new ConfiguracionPartida(4, 4, 5, 5),
                new DadoFijo(valoresDado)
        );
        partida.iniciarPartida();
        return partida;
    }

    @Test
    void debeObtenerResultadoDadoFijo() {
        Partida partida = crearPartida(4);
        DadoLanzadoDTO resultado = gestorDado.lanzarDado(partida);
        assertEquals(4, resultado.getResultadoDado());
        assertEquals(1L, resultado.getIdPartida());
        assertEquals(101L, resultado.getIdJugador());
    }

    @Test
    void debeObtenerFichasMoviblesAlSacarCinco() {
        Partida partida = crearPartida(5);
        DadoLanzadoDTO resultado = gestorDado.lanzarDado(partida);
        assertEquals(5, resultado.getResultadoDado());
        assertEquals(4, resultado.getFichasMovibles().size());
    }

    @Test
    void debeConvertirFichasDisponiblesEnDTO() {
        Partida partida = crearPartida(5);
        gestorDado.lanzarDado(partida);
        List<FichaDTO> fichas = gestorDado.obtenerFichasMovibles(partida);
        assertEquals(4, fichas.size());
        for (FichaDTO fichaDTO : fichas) {
            assertNotNull(fichaDTO.getIdFicha());
            assertTrue(
                    jugador1.getFichas().stream()
                            .anyMatch(ficha ->
                                    ficha.getIdFicha().equals(
                                            fichaDTO.getIdFicha()
                                    )
                            )
            );
        }
    }

    @Test
    void debeDevolverListaVaciaSinMovimientosDisponibles() {
        Partida partida = crearPartida(3);
        DadoLanzadoDTO resultado = gestorDado.lanzarDado(partida);
        assertEquals(3, resultado.getResultadoDado());
        assertTrue(resultado.getFichasMovibles().isEmpty());
    }

    @Test
    void debeCambiarTurnoSinMovimientosDisponibles() {
        Partida partida = crearPartida(2);
        DadoLanzadoDTO resultado = gestorDado.lanzarDado(partida);

        // El DTO conserva al jugador que lanzó.
        assertEquals(101L, resultado.getIdJugador());

        // El dominio ya cambió al siguiente jugador.
        assertEquals(102L, partida.getTurnoActual().getJugadorActual().getIdJugador());
    }

    @Test
    void debeOtorgarLanzamientoAdicionalAlSacarSeis() {
        Partida partida = crearPartida(6);
        DadoLanzadoDTO resultado = gestorDado.lanzarDado(partida);
        assertEquals(6, resultado.getResultadoDado());
        assertEquals(1, partida.getTurnoActual().getLanzamientosPendientes());
        assertEquals(101L, partida.getTurnoActual().getJugadorActual().getIdJugador());
    }

    @Test
    void debeAplicarPenalizacionPorTresSeises() {
        Partida partida = crearPartida(6, 6, 6);
        Ficha ficha = jugador1.getFichas().get(0);

        // Colocar una ficha en el tablero para la prueba.
        partida.getTablero().incorporarFichaAlTablero(ficha);
        assertEquals(EstadoFicha.EN_TABLERO, ficha.getEstado());

        // Primer lanzamiento.
        DadoLanzadoDTO primerResultado = gestorDado.lanzarDado(partida);
        assertEquals(6, primerResultado.getResultadoDado());
        partida.solicitarMovimiento(ficha.getIdFicha().intValue());

        // Segundo lanzamiento.
        DadoLanzadoDTO segundoResultado = gestorDado.lanzarDado(partida);
        assertEquals(6, segundoResultado.getResultadoDado());
        partida.solicitarMovimiento(ficha.getIdFicha().intValue());

        // Tercer lanzamiento.
        DadoLanzadoDTO tercerResultado = gestorDado.lanzarDado(partida);
        assertEquals(6, tercerResultado.getResultadoDado());
        assertEquals(101L, tercerResultado.getIdJugador());

        // La ficha penalizada regresa a la base.
        assertEquals(EstadoFicha.EN_BASE, ficha.getEstado());

        // El turno pasa al siguiente jugador.
        assertEquals(102L, partida.getTurnoActual().getJugadorActual().getIdJugador());
        assertTrue(tercerResultado.getFichasMovibles().isEmpty());
    }
}