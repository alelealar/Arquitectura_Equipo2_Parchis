package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.servidor.dominio.CasillaNormal;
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
import java.util.Map;

import static com.eq2.parchis.servidor.TableroDePrueba.colocarFicha;
import static org.junit.jupiter.api.Assertions.*;

/** El tablero descrito con DTOs: posiciones, cambios tras mover y fichas movibles. */
class GestorTableroTest {

    private final GestorTablero gestor = new GestorTablero();
    private final GestorFichas fichas = new GestorFichas();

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
    void alIniciarTodasLasFichasEstanEnLaBase() {
        Map<Long, FichaDTO> todas = gestor.obtenerFichas(partida);

        assertEquals(8, todas.size());
        assertTrue(todas.values().stream().allMatch(f -> f.getEstado() == EstadoFicha.EN_BASE));
    }

    @Test
    void soloReportaLaFichaQueSeMovio() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 0);
        colocarFicha(partida, ficha(vale, 0), 0);
        Map<Long, FichaDTO> antes = gestor.obtenerFichas(partida);
        lanzar(4);

        fichas.moverFicha(partida, ficha.getIdFicha());
        List<FichaDTO> cambiadas = gestor.compararCambios(antes, partida, ficha.getIdFicha());

        assertEquals(1, cambiadas.size());
        assertEquals(ficha.getIdFicha(), cambiadas.get(0).getIdFicha());
        assertEquals(casilla(ficha), cambiadas.get(0).getNumeroCasilla());
    }

    @Test
    void unaCapturaReportaTambienLaFichaRival() {
        Ficha atacante = ficha(oliver, 0);
        colocarFicha(partida, atacante, 0);
        // La rival queda en la primera casilla normal delante de la atacante.
        int pasos = 1;
        while (!(partida.getTablero().getCasillas().get(avanzar(casilla(atacante), pasos) - 1) instanceof CasillaNormal)) {
            pasos++;
        }
        int salidaVale = partida.getTablero().getCasillaSalidaJugador(vale).getNumeroCasilla();
        Ficha rival = ficha(vale, 0);
        colocarFicha(partida, rival, Math.floorMod(avanzar(casilla(atacante), pasos) - salidaVale, 68));
        Map<Long, FichaDTO> antes = gestor.obtenerFichas(partida);
        lanzar(pasos);

        fichas.moverFicha(partida, atacante.getIdFicha());
        List<FichaDTO> cambiadas = gestor.compararCambios(antes, partida, atacante.getIdFicha());

        assertEquals(List.of(atacante.getIdFicha(), rival.getIdFicha()),
                cambiadas.stream().map(FichaDTO::getIdFicha).toList());
        assertEquals(EstadoFicha.EN_BASE, cambiadas.get(1).getEstado());
    }

    @Test
    void laFichaMovidaSeReportaAunqueRegreseAlMismoLugar() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 68);
        Map<Long, FichaDTO> antes = gestor.obtenerFichas(partida);
        lanzar(4);

        // Del paso 5 del pasillo rebota en la meta y vuelve al 5.
        fichas.moverFicha(partida, ficha.getIdFicha());
        List<FichaDTO> cambiadas = gestor.compararCambios(antes, partida, ficha.getIdFicha());

        assertEquals(List.of(ficha.getIdFicha()), cambiadas.stream().map(FichaDTO::getIdFicha).toList());
        assertEquals(5, cambiadas.get(0).getPasosDados());
    }

    @Test
    void sinMovimientoPendienteNoHayFichasMovibles() {
        colocarFicha(partida, ficha(oliver, 0), 0);

        assertTrue(gestor.obtenerFichasMovibles(partida).isEmpty());
    }

    @Test
    void lasFichasMoviblesNoIncluyenLasDeLaBase() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 0);
        lanzar(5);

        List<FichaDTO> movibles = gestor.obtenerFichasMovibles(partida);

        assertEquals(List.of(ficha.getIdFicha()), movibles.stream().map(FichaDTO::getIdFicha).toList());
    }
}
