package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.servidor.dominio.ConfiguracionPartida;
import com.eq2.parchis.servidor.dominio.Ficha;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import static com.eq2.parchis.servidor.TableroDePrueba.colocarFicha;
import static org.junit.jupiter.api.Assertions.*;

/** Quién puede mover una ficha: el jugador en turno con un movimiento pendiente. */
class GestorTurnoMovimientoTest {

    private final GestorTurno gestor = new GestorTurno();

    private final Deque<Integer> dados = new ArrayDeque<>();
    private Partida partida;
    private Jugador oliver;
    private Jugador vale;

    @BeforeEach
    void preparar() {
        oliver = new Jugador(101L, "Oliver", ColorJugador.ROJO, null);
        vale = new Jugador(102L, "Vale", ColorJugador.AZUL, null);
        partida = new Partida(1L, List.of(oliver, vale), new ConfiguracionPartida(), dados::poll);
        partida.iniciarPartida();
    }

    // Lanza el dado con un valor fijo para el jugador en turno.
    private void lanzar(int valor) {
        dados.add(valor);
        partida.lanzarDado();
    }

    private static Ficha ficha(Jugador jugador, int indice) {
        return jugador.getFichas().get(indice);
    }

    private static int casilla(Ficha ficha) {
        return ficha.getCasillaActual().getNumeroCasilla();
    }

    // Casilla que queda a cierto número de pasos, dando la vuelta en la 68.
    private static int avanzar(int casilla, int pasos) {
        return (casilla - 1 + pasos) % 68 + 1;
    }

    @Test
    void sinLanzarElDadoNoPuedeMover() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> gestor.validarMovimiento(partida, 101L));
        assertEquals("No tienes movimientos pendientes; primero lanza el dado.", e.getMessage());
    }

    @Test
    void fueraDeTurnoNoPuedeMover() {
        colocarFicha(partida, ficha(oliver, 0), 0);
        lanzar(4);

        assertThrows(IllegalStateException.class, () -> gestor.validarMovimiento(partida, 102L));
    }

    @Test
    void conUnMovimientoPendientePuedeMover() {
        colocarFicha(partida, ficha(oliver, 0), 0);
        lanzar(4);

        assertDoesNotThrow(() -> gestor.validarMovimiento(partida, 101L));
    }
}
