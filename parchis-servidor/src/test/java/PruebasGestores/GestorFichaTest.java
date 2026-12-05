package PruebasGestores;

import com.eq2.parchis.comunes.dtos.FichaIncorporadaDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;

import Dado.DadoFijo;
import com.eq2.parchis.servidor.dominio.*;
import com.eq2.parchis.servidor.gestores.GestorFichas;
import com.eq2.parchis.servidor.gestores.IGestorFichas;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GestorFichaTest {

    private IGestorFichas gestorFicha;
    private Jugador jugador1;
    private Jugador jugador2;

    @BeforeEach
    void setUp() {
        gestorFicha = new GestorFichas();
        jugador1 = new Jugador(101L, "Oliver", ColorJugador.ROJO, null);
        jugador2 = new Jugador(102L, "Vale", ColorJugador.AZUL, null);
    }

    private Partida crearPartida(int... resultadosDado) {
        ConfiguracionPartida configuracion = new ConfiguracionPartida(4, 4, 5, 5);
        Partida partida = new Partida(
                1L,
                List.of(jugador1, jugador2),
                configuracion,
                new DadoFijo(resultadosDado)
        );
        partida.iniciarPartida();
        return partida;
    }

    //      Incorporación exitosa.
    @Test
    void debeIncorporarFichaConCinco() {
        Partida partida = crearPartida(5);
        Ficha ficha = jugador1.getFichas().get(0);
        partida.lanzarDado();
        FichaIncorporadaDTO resultado =
                gestorFicha.incorporarFicha(
                        partida,
                        jugador1.getIdJugador(),
                        ficha.getIdFicha()
                );

        assertEquals(EstadoFicha.EN_TABLERO, ficha.getEstado());
        assertEquals(partida.getTablero().getCasillaSalidaJugador(jugador1), ficha.getCasillaActual());
        assertEquals(ficha.getIdFicha(), resultado.getFichaIncorporada().getIdFicha());
        assertEquals(EstadoFicha.EN_TABLERO, resultado.getFichaIncorporada().getEstado());
        assertFalse(resultado.huboCaptura());
        assertNull(resultado.getFichaCapturada());
        assertEquals(jugador2, partida.getTurnoActual().getJugadorActual());
    }

    // Incorporar sin lanzar el dado.
    @Test
    void debeRechazarIncorporacionSinLanzamiento() {
        Partida partida = crearPartida(5);
        Ficha ficha = jugador1.getFichas().get(0);
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> gestorFicha.incorporarFicha(
                        partida,
                        jugador1.getIdJugador(),
                        ficha.getIdFicha()
                )
        );
        assertTrue(excepcion.getMessage().contains("5"));
        assertEquals(EstadoFicha.EN_BASE, ficha.getEstado());
    }

    // Número incorrecto.
    @Test
    void debeRechazarIncorporacionConNumeroIncorrecto() {
        Partida partida = crearPartida(6);
        Ficha ficha = jugador1.getFichas().get(0);
        partida.lanzarDado();
        assertThrows(
                IllegalStateException.class,
                () -> gestorFicha.incorporarFicha(
                        partida,
                        jugador1.getIdJugador(),
                        ficha.getIdFicha()
                )
        );
        assertEquals(EstadoFicha.EN_BASE, ficha.getEstado());
    }

    // Casilla de salida bloqueada.
    @Test
    void debeRechazarIncorporacionConSalidaBloqueada() {
        Partida partida = crearPartida(5);
        Ficha ficha1 = jugador1.getFichas().get(0);
        Ficha ficha2 = jugador1.getFichas().get(1);
        Ficha ficha3 = jugador1.getFichas().get(2);
        partida.getTablero().incorporarFichaAlTablero(ficha1);
        partida.getTablero().incorporarFichaAlTablero(ficha2);
        partida.getTurnoActual().registrarLanzamiento();
        partida.getTurnoActual().agregarMovimiento(5);
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> gestorFicha.incorporarFicha(
                        partida,
                        jugador1.getIdJugador(),
                        ficha3.getIdFicha()
                )
        );
        assertTrue(excepcion.getMessage().contains("bloqueada"));
        assertEquals(EstadoFicha.EN_BASE, ficha3.getEstado());
        assertEquals(
                2,
                partida.getTablero()
                        .getCasillaSalidaJugador(jugador1)
                        .getFichas().size()
        );
    }

    // Jugador fuera de turno.
    @Test
    void debeRechazarJugadorFueraDeTurno() {
        Partida partida = crearPartida(5);
        partida.lanzarDado();
        Ficha ficha = jugador2.getFichas().get(0);
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> gestorFicha.incorporarFicha(
                        partida,
                        jugador2.getIdJugador(),
                        ficha.getIdFicha()
                )
        );
        assertEquals("No es el turno del jugador.", excepcion.getMessage());
        assertEquals(EstadoFicha.EN_BASE, ficha.getEstado());
    }

    // Ficha perteneciente a otro jugador.
    @Test
    void debeRechazarFichaDeOtroJugador() {
        Partida partida = crearPartida(5);
        partida.lanzarDado();
        Ficha fichaRival = jugador2.getFichas().get(0);
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> gestorFicha.incorporarFicha(
                        partida,
                        jugador1.getIdJugador(),
                        fichaRival.getIdFicha()
                )
        );
        assertTrue(excepcion.getMessage().contains("no pertenece"));
        assertEquals(EstadoFicha.EN_BASE, fichaRival.getEstado());
    }

    // Ficha que ya está incorporada.
    @Test
    void debeRechazarFichaQueYaEstaEnTablero() {
        Partida partida = crearPartida(5);
        Ficha ficha = jugador1.getFichas().get(0);
        partida.getTablero().incorporarFichaAlTablero(ficha);
        partida.lanzarDado();
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> gestorFicha.incorporarFicha(
                        partida,
                        jugador1.getIdJugador(),
                        ficha.getIdFicha()
                )
        );
        assertEquals("La ficha no se encuentra en la base.", excepcion.getMessage());
        assertEquals(EstadoFicha.EN_TABLERO, ficha.getEstado());
    }

    // Número de salida personalizado.
    @Test
    void debeIncorporarConNumeroSalidaPersonalizado() {
        ConfiguracionPartida configuracion = new ConfiguracionPartida(4, 4, 5, 4);
        Partida partida = new Partida(
                1L,
                List.of(jugador1, jugador2),
                configuracion,
                new DadoFijo(4)
        );
        partida.iniciarPartida();
        Ficha ficha = jugador1.getFichas().get(0);
        partida.lanzarDado();
        FichaIncorporadaDTO resultado =
                gestorFicha.incorporarFicha(
                        partida,
                        jugador1.getIdJugador(),
                        ficha.getIdFicha()
                );

        assertEquals(EstadoFicha.EN_TABLERO, ficha.getEstado());
        assertEquals(ficha.getIdFicha(), resultado.getFichaIncorporada().getIdFicha());
    }

    // Capturar rival al salir de la base.
    @Test
    void debeCapturarFichaRivalEnSalida() {
        Partida partida = crearPartida(5);
        Ficha ficha = jugador1.getFichas().get(0);
        Ficha fichaRival = jugador2.getFichas().get(0);
        var casillaSalida = partida.getTablero().getCasillaSalidaJugador(jugador1);
        // Colocar una ficha rival en la salida.
        fichaRival.setEstadoFicha(EstadoFicha.EN_TABLERO);
        fichaRival.setCasillaActual(casillaSalida);
        casillaSalida.getFichas().add(fichaRival);
        partida.lanzarDado();
        FichaIncorporadaDTO resultado =
                gestorFicha.incorporarFicha(
                        partida,
                        jugador1.getIdJugador(),
                        ficha.getIdFicha()
                );
        assertEquals(EstadoFicha.EN_BASE, fichaRival.getEstado());
        assertTrue(resultado.huboCaptura());
        assertNotNull(resultado.getFichaCapturada());
        assertEquals(fichaRival.getIdFicha(), resultado.getFichaCapturada().getIdFicha());
        assertEquals(EstadoFicha.EN_BASE, resultado.getFichaCapturada().getEstado());

        assertFalse(casillaSalida.getFichas().contains(fichaRival));
    }

    // Partida sin iniciar.
    @Test
    void debeRechazarPartidaSinIniciar() {
        Partida partida = new Partida(
                1L,
                List.of(jugador1, jugador2),
                new ConfiguracionPartida(4, 4, 5, 5),
                new DadoFijo(5)
        );
        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> gestorFicha.incorporarFicha(
                        partida,
                        jugador1.getIdJugador(),
                        1L
                )
        );
        assertEquals("La partida no se encuentra en curso.", excepcion.getMessage());
    }

    // Partida inexistente.
    @Test
    void debeRechazarPartidaInexistente() {

        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> gestorFicha.incorporarFicha(
                        null,
                        jugador1.getIdJugador(),
                        1L
                )
        );
        assertEquals("La partida no existe.", excepcion.getMessage());
    }

    // Identificador de ficha nulo.
    @Test
    void debeRechazarIdentificadorFichaNulo() {
        Partida partida = crearPartida(5);
        partida.lanzarDado();
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> gestorFicha.incorporarFicha(
                        partida,
                        jugador1.getIdJugador(),
                        null
                )
        );
        assertEquals("El identificador de la ficha es obligatorio.", excepcion.getMessage());
    }
}