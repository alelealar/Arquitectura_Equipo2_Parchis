package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;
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

/** Validar y mover fichas que ya están en el tablero, con dado fijo. */
class GestorFichasTest {

    private final GestorFichas gestor = new GestorFichas();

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
    void avanzaLaFichaYPasaElTurno() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 0);
        int origen = casilla(ficha);
        lanzar(4);

        gestor.validarMovimiento(partida, 101L, ficha.getIdFicha());
        int usado = gestor.moverFicha(partida, ficha.getIdFicha());

        assertEquals(4, usado);
        assertEquals(avanzar(origen, 4), casilla(ficha));
        assertEquals(4, ficha.getPasosDados());
        assertEquals(102L, partida.getTurnoActual().getJugadorActual().getIdJugador());
    }

    @Test
    void conUnSeisConservaElTurnoParaVolverALanzar() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 0);
        lanzar(6);

        gestor.moverFicha(partida, ficha.getIdFicha());

        assertEquals(101L, partida.getTurnoActual().getJugadorActual().getIdJugador());
        assertEquals(1, partida.getTurnoActual().getLanzamientosPendientes());
        assertTrue(partida.getTurnoActual().getMovimientosPendientes().isEmpty());
    }

    @Test
    void rechazaUnaFichaQueSigueEnLaBase() {
        colocarFicha(partida, ficha(oliver, 0), 0);
        lanzar(5);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> gestor.validarMovimiento(partida, 101L, ficha(oliver, 1).getIdFicha()));
        assertEquals("La ficha sigue en la base.", e.getMessage());
    }

    @Test
    void rechazaUnaFichaAjena() {
        colocarFicha(partida, ficha(oliver, 0), 0);
        colocarFicha(partida, ficha(vale, 0), 0);
        lanzar(3);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> gestor.validarMovimiento(partida, 101L, ficha(vale, 0).getIdFicha()));
        assertEquals("La ficha no es tuya.", e.getMessage());
    }

    @Test
    void rechazaUnaFichaQueYaLlegoALaMeta() {
        Ficha enMeta = ficha(oliver, 0);
        colocarFicha(partida, ficha(oliver, 1), 0);
        enMeta.setEstadoFicha(EstadoFicha.EN_META);
        lanzar(3);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> gestor.validarMovimiento(partida, 101L, enMeta.getIdFicha()));
        assertEquals("La ficha ya está en la meta.", e.getMessage());
    }

    @Test
    void rechazaUnaFichaQueNoExiste() {
        colocarFicha(partida, ficha(oliver, 0), 0);
        lanzar(3);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> gestor.validarMovimiento(partida, 101L, 999L));
        assertEquals("La ficha no existe.", e.getMessage());
    }

    @Test
    void rechazaSiHayUnaBarreraEnElCamino() {
        Ficha bloqueada = ficha(oliver, 0);
        colocarFicha(partida, bloqueada, 0);
        colocarFicha(partida, ficha(oliver, 1), 20);
        // Dos fichas de Vale forman barrera dos casillas adelante de la ficha de Oliver.
        int salidaVale = partida.getTablero().getCasillaSalidaJugador(vale).getNumeroCasilla();
        int pasosVale = Math.floorMod(avanzar(casilla(bloqueada), 2) - salidaVale, 68);
        colocarFicha(partida, ficha(vale, 0), pasosVale);
        colocarFicha(partida, ficha(vale, 1), pasosVale);
        assertTrue(ficha(vale, 0).getCasillaActual().isHayBarrera());
        lanzar(4);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> gestor.validarMovimiento(partida, 101L, bloqueada.getIdFicha()));
        assertEquals("Hay una barrera en el camino.", e.getMessage());
        assertDoesNotThrow(() -> gestor.validarMovimiento(partida, 101L, ficha(oliver, 1).getIdFicha()));
    }
}
