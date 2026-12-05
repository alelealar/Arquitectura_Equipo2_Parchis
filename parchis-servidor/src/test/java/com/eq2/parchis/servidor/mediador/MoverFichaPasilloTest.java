package com.eq2.parchis.servidor.mediador;

import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;
import com.eq2.parchis.comunes.dtos.SolicitudMoverFichaDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.servidor.dominio.ConfiguracionPartida;
import com.eq2.parchis.servidor.dominio.Ficha;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.gestores.GestorDado;
import com.eq2.parchis.servidor.gestores.GestorFichas;
import com.eq2.parchis.servidor.gestores.GestorTablero;
import com.eq2.parchis.servidor.gestores.GestorTurno;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoMovimiento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;

import static com.eq2.parchis.servidor.TableroDePrueba.colocarFicha;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Mover fichas al final del recorrido: entrada al pasillo, llegada exacta a la meta y rebote.
 * La entrada al pasillo es después de 63 pasos y la meta está en el paso 7 del pasillo.
 */
class MoverFichaPasilloTest {

    private final Deque<Integer> dados = new ArrayDeque<>();
    private Partida partida;
    private Jugador oliver;
    private Jugador vale;
    private MediadorServidor mediador;

    @BeforeEach
    void preparar() {
        oliver = new Jugador(101L, "Oliver", ColorJugador.ROJO, null);
        vale = new Jugador(102L, "Vale", ColorJugador.AZUL, null);
        partida = new Partida(1L, List.of(oliver, vale), new ConfiguracionPartida(), dados::poll);
        partida.iniciarPartida();
        mediador = new MediadorServidor(new GestorTurno(), new GestorDado(),
                new GestorFichas(), new GestorTablero(), null, Map.of(1L, partida));
    }

    private void lanzar(int valor) {
        dados.add(valor);
        partida.lanzarDado();
    }

    private ResultadoMovimiento mover(Ficha ficha) {
        return mediador.moverFicha(new SolicitudMoverFichaDTO(1L, ficha.getIdFicha()), 101L);
    }

    private static Ficha ficha(Jugador jugador, int indice) {
        return jugador.getFichas().get(indice);
    }

    private static FichaDTO cambiada(ResultadoMovimiento resultado, Ficha ficha) {
        return resultado.getFichaMovida().getFichasCambiadas().stream()
                .filter(f -> f.getIdFicha().equals(ficha.getIdFicha()))
                .findFirst().orElseThrow();
    }

    @Test
    void alPasarLos63PasosEntraAlPasillo() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 60);
        lanzar(5);

        ResultadoMovimiento resultado = mover(ficha);

        FichaDTO dto = cambiada(resultado, ficha);
        assertEquals(EstadoFicha.EN_PASILLO, dto.getEstado());
        assertEquals(2, dto.getPasosDados());
        assertNull(dto.getNumeroCasilla());
        assertTrue(resultado.huboCambioTurno());
    }

    @Test
    void conElNumeroExactoLlegaALaMetaYGanaDiezCasillas() {
        Ficha ficha = ficha(oliver, 0);
        Ficha otra = ficha(oliver, 1);
        colocarFicha(partida, ficha, 66);
        colocarFicha(partida, otra, 0);
        lanzar(4);

        ResultadoMovimiento resultado = mover(ficha);

        FichaMovidaDTO movida = resultado.getFichaMovida();
        assertEquals(4, movida.getValorUsado());
        assertEquals(EstadoFicha.EN_META, cambiada(resultado, ficha).getEstado());
        assertTrue(movida.isBonoPendiente());
        assertEquals(10, movida.getValorBono());
        // El premio de 10 casillas se usa con otra ficha, sin cambiar el turno.
        assertFalse(resultado.huboCambioTurno());
        assertEquals(List.of(otra.getIdFicha()),
                movida.getFichasMovibles().stream().map(FichaDTO::getIdFicha).toList());

        ResultadoMovimiento premio = mover(otra);
        assertEquals(10, premio.getFichaMovida().getValorUsado());
        assertFalse(premio.getFichaMovida().isBonoPendiente());
        assertEquals(10, cambiada(premio, otra).getPasosDados());
        assertTrue(premio.huboCambioTurno());
    }

    @Test
    void siNingunaFichaPuedeUsarElPremioPasaElTurno() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 66);
        lanzar(4);

        ResultadoMovimiento resultado = mover(ficha);

        assertEquals(EstadoFicha.EN_META, ficha.getEstado());
        assertTrue(resultado.getFichaMovida().getFichasMovibles().isEmpty());
        assertFalse(resultado.getFichaMovida().isBonoPendiente());
        assertTrue(resultado.getFichaMovida().isBonoPerdido());
        assertEquals(10, resultado.getFichaMovida().getValorBono());
        assertTrue(resultado.huboCambioTurno());
    }

    @Test
    void siSePasaDeLaMetaRebota() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 68);
        assertEquals(5, ficha.getPasosDados());
        lanzar(4);

        ResultadoMovimiento resultado = mover(ficha);

        // Del 5 avanza 2 hasta la meta y regresa 2: queda en el 5.
        FichaDTO dto = cambiada(resultado, ficha);
        assertEquals(EstadoFicha.EN_PASILLO, dto.getEstado());
        assertEquals(5, dto.getPasosDados());
        assertTrue(resultado.huboCambioTurno());
    }

    @Test
    void conUnSeisRebotaYConservaElTurno() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 68);
        lanzar(6);

        ResultadoMovimiento resultado = mover(ficha);

        assertEquals(3, cambiada(resultado, ficha).getPasosDados());
        assertFalse(resultado.huboCambioTurno());
        assertEquals(1, partida.getTurnoActual().getLanzamientosPendientes());
    }

    @Test
    void unaBarreraDespuesDeLaEntradaAlPasilloNoBloquea() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 62);
        // Barrera de Vale dos casillas adelante, donde la ficha ya no pasa porque entra al pasillo.
        int destino = (ficha.getCasillaActual().getNumeroCasilla() - 1 + 2) % 68 + 1;
        int salidaVale = partida.getTablero().getCasillaSalidaJugador(vale).getNumeroCasilla();
        int pasosVale = Math.floorMod(destino - salidaVale, 68);
        colocarFicha(partida, ficha(vale, 0), pasosVale);
        colocarFicha(partida, ficha(vale, 1), pasosVale);
        assertTrue(ficha(vale, 0).getCasillaActual().isHayBarrera());
        lanzar(4);

        ResultadoMovimiento resultado = mover(ficha);

        FichaDTO dto = cambiada(resultado, ficha);
        assertEquals(EstadoFicha.EN_PASILLO, dto.getEstado());
        assertEquals(3, dto.getPasosDados());
    }

    @Test
    void unaFichaEnLaMetaYaNoSePuedeMover() {
        Ficha ficha = ficha(oliver, 0);
        colocarFicha(partida, ficha, 66);
        colocarFicha(partida, ficha(oliver, 1), 0);
        lanzar(4);
        mover(ficha);

        IllegalStateException e = assertThrows(IllegalStateException.class, () -> mover(ficha));
        assertEquals("La ficha ya está en la meta.", e.getMessage());
    }
}
