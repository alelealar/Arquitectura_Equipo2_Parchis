package PruebasGestores;

import Dado.DadoFijo;
import com.eq2.parchis.comunes.enums.ColorJugador;

import com.eq2.parchis.servidor.dominio.ConfiguracionPartida;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;

import com.eq2.parchis.servidor.gestores.GestorTurno;
import com.eq2.parchis.servidor.gestores.IGestorTurno;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GestorTurnoTest {

    private IGestorTurno gestorTurno;
    private Partida partida;
    private Jugador jugador1;
    private Jugador jugador2;

    @BeforeEach
    void prepararPrueba() {

        gestorTurno = new GestorTurno();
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
        partida = new Partida(
                1L,
                List.of(jugador1, jugador2),
                new ConfiguracionPartida(4, 4, 5, 5),
                new DadoFijo(5)
        );

        partida.iniciarPartida();
    }

    @Test
    void debeReconocerJugadorEnTurno() {
        assertTrue(gestorTurno.esTurnoDelJugador(partida, 101L));
        assertFalse(gestorTurno.esTurnoDelJugador(partida, 102L));
    }

    @Test
    void debePermitirLanzamientoJugadorEnTurno() {
        assertDoesNotThrow(() -> gestorTurno.validarLanzamiento(partida, 101L));
    }

    @Test
    void debeRechazarJugadorFueraDeTurno() {
        IllegalStateException excepcion = assertThrows(IllegalStateException.class, () -> gestorTurno.validarLanzamiento(partida, 102L));
        assertEquals("No es el turno del jugador.", excepcion.getMessage());
    }

    @Test
    void debeRechazarPartidaInexistente() {
        IllegalStateException excepcion = assertThrows(IllegalStateException.class,
                () -> gestorTurno.validarLanzamiento(
                        null, 101L
                )
        );
        assertEquals("La partida no existe.", excepcion.getMessage());
    }

    @Test
    void debeRechazarPartidaNoIniciada() {
        Partida partidaSinIniciar = new Partida(
                2L,
                List.of(jugador1, jugador2),
                new ConfiguracionPartida(4, 4, 5, 5),
                new DadoFijo(5)
        );
        IllegalStateException excepcion = assertThrows(IllegalStateException.class,
                () -> gestorTurno.validarLanzamiento(
                        partidaSinIniciar, 101L
                )
        );
        assertEquals("La partida no se encuentra en curso.", excepcion.getMessage());
    }

    @Test
    void debeRechazarJugadorSinLanzamientosPendientes() {
        partida.getTurnoActual().registrarLanzamiento();
        IllegalStateException excepcion = assertThrows(IllegalStateException.class,
                () -> gestorTurno.validarLanzamiento(
                        partida, 101L
                )
        );
        assertEquals("El jugador no tiene lanzamientos pendientes.", excepcion.getMessage());
    }

    @Test
    void debeRechazarJugadorConMovimientosPendientes() {
        partida.getTurnoActual().agregarMovimiento(5);
        IllegalStateException excepcion = assertThrows(IllegalStateException.class,
                () -> gestorTurno.validarLanzamiento(
                        partida, 101L
                )
        );
        assertEquals("El jugador tiene movimientos pendientes.", excepcion.getMessage());
    }

    @Test
    void debeObtenerIdJugadorActual() {
        assertEquals(101L, gestorTurno.obtenerIdJugadorActual(partida));
    }
}