package PruebasDominio;

import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.servidor.Dados.DadoAleatorio;
import com.eq2.parchis.servidor.dominio.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PartidaCapturaBono20Test {
    private Partida partida;
    private Jugador jugadorAtacante;
    private Jugador jugadorRival;
    private Ficha fichaAtacante;
    private Ficha fichaRival;

    @BeforeEach
    void setUp() {
        jugadorAtacante = new Jugador(10L, "Jugador 1", ColorJugador.ROJO, "avatar1");
        jugadorRival = new Jugador(20L, "Jugador 2", ColorJugador.AZUL, "avatar2");

        partida = new Partida(
                1L,
                List.of(jugadorAtacante, jugadorRival),
                new ConfiguracionPartida(),
                new DadoAleatorio()
        );
        partida.iniciarPartida();

        fichaAtacante = jugadorAtacante.getFichas().get(0);
        fichaRival = jugadorRival.getFichas().get(0);
    }

    private Casilla casillaPorNumero(int numero) {
        return partida.getTablero().getCasillas().stream()
                .filter(c -> c.getNumeroCasilla() == numero)
                .findFirst()
                .orElseThrow();
    }

    @Test
    void capturaRivalEnviaABaseYActivaBonoDe20() {
        Casilla casillaObjetivo = casillaPorNumero(12);
        fichaRival.setCasillaActual(casillaObjetivo);
        fichaRival.setEstadoFicha(EstadoFicha.EN_TABLERO);
        casillaObjetivo.getFichas().add(fichaRival);

        Casilla casillaInicial = casillaPorNumero(7);
        fichaAtacante.setCasillaActual(casillaInicial);
        fichaAtacante.setEstadoFicha(EstadoFicha.EN_TABLERO);
        casillaInicial.getFichas().add(fichaAtacante);

        partida.getTurnoActual().getMovimientosPendientes().add(5);
        partida.solicitarMovimiento(fichaAtacante.getIdFicha().intValue());

        assertEquals(EstadoFicha.EN_BASE, fichaRival.getEstado());
        assertTrue(partida.isBonoCapturaPendiente());
        assertFalse(partida.isBonoCapturaPerdido());
        assertTrue(partida.getTurnoActual().getMovimientosPendientes().contains(20));
    }

    @Test
    void jugadorEligeFichaParaUsarBonoDe20() {
        Ficha segundaFichaPropia = new Ficha(102L, jugadorAtacante);
        jugadorAtacante.getFichas().add(segundaFichaPropia);

        Casilla casillaFicha2 = casillaPorNumero(15);
        segundaFichaPropia.setCasillaActual(casillaFicha2);
        segundaFichaPropia.setEstadoFicha(EstadoFicha.EN_TABLERO);
        casillaFicha2.getFichas().add(segundaFichaPropia);

        Casilla casillaRival = casillaPorNumero(12);
        fichaRival.setCasillaActual(casillaRival);
        fichaRival.setEstadoFicha(EstadoFicha.EN_TABLERO);
        casillaRival.getFichas().add(fichaRival);

        Casilla casillaAtacante = casillaPorNumero(7);
        fichaAtacante.setCasillaActual(casillaAtacante);
        fichaAtacante.setEstadoFicha(EstadoFicha.EN_TABLERO);
        casillaAtacante.getFichas().add(fichaAtacante);

        partida.getTurnoActual().getMovimientosPendientes().add(5);
        partida.solicitarMovimiento(fichaAtacante.getIdFicha().intValue());

        assertTrue(partida.isBonoCapturaPendiente());

        int casillaAntes = segundaFichaPropia.getCasillaActual().getNumeroCasilla();
        partida.solicitarMovimiento(segundaFichaPropia.getIdFicha().intValue());

        assertEquals(casillaAntes + 20, segundaFichaPropia.getCasillaActual().getNumeroCasilla());
        assertFalse(partida.isBonoCapturaPendiente());
        assertFalse(partida.getTurnoActual().getMovimientosPendientes().contains(20));
    }

    @Test
    void bonoDe20SePierdeSiNoHayMovimientoValido() {
        Casilla casillaRival = casillaPorNumero(12);
        fichaRival.setCasillaActual(casillaRival);
        fichaRival.setEstadoFicha(EstadoFicha.EN_TABLERO);
        casillaRival.getFichas().add(fichaRival);

        Casilla casillaAtacante = casillaPorNumero(7);
        fichaAtacante.setCasillaActual(casillaAtacante);
        fichaAtacante.setEstadoFicha(EstadoFicha.EN_TABLERO);
        casillaAtacante.getFichas().add(fichaAtacante);

        // Bloqueamos el trayecto del bono de 20 para que no exista movimiento válido.
        casillaPorNumero(15).setHayBarrera(true);

        partida.getTurnoActual().getMovimientosPendientes().add(5);
        partida.solicitarMovimiento(fichaAtacante.getIdFicha().intValue());

        assertTrue(partida.isBonoCapturaPerdido());
        assertFalse(partida.isBonoCapturaPendiente());
        assertFalse(partida.getTurnoActual().getMovimientosPendientes().contains(20));
    }
}