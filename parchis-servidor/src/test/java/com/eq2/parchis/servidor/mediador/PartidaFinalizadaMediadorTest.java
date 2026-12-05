package com.eq2.parchis.servidor.mediador;

import com.eq2.parchis.comunes.dtos.*;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.comunes.enums.EstadoPartida;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.gestores.*;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoMovimiento;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class PartidaFinalizadaMediadorTest {
    @Test
    void moverFichaCuandoPartidaFinalizaConstruyeRankingNumeradoYDto() {
        Partida partida = new Partida(1L);
        Jugador j1 = new Jugador(10L, "Ale", ColorJugador.ROJO, "avatar1.png");
        Jugador j2 = new Jugador(20L, "Rival", ColorJugador.AZUL, "avatar2.png");
        partida.agregarJugador(j1);
        partida.agregarJugador(j2);
        partida.setEstadoPartida(EstadoPartida.FINALIZADA);
        partida.setEstadoPartida(EstadoPartida.FINALIZADA);

        Map<Long, Partida> partidas = new HashMap<>();
        partidas.put(1L, partida);

        MediadorServidor mediador = crearMediadorConStubs(partidas, partida, j1, j2, 6);

        ResultadoMovimiento resultado = mediador.moverFicha(new SolicitudMoverFichaDTO(1L, 100L), 10L);

        assertNotNull(resultado);
        assertTrue(resultado.partidaFinalizada());

        PartidaFinalizadaDTO dto = resultado.getPartidaFinalizada();
        assertNotNull(dto);
        assertEquals(1L, dto.getIdPartida());
        assertEquals(10L, dto.getIdGanador());
        assertEquals("Ale", dto.getNombreGanador());
        assertEquals(2, dto.getRanking().size());
        assertEquals(1, dto.getRanking().get(0).getPosicion());
        assertEquals(2, dto.getRanking().get(1).getPosicion());
        assertTrue(dto.getRanking().get(0).getPuntaje() >= dto.getRanking().get(1).getPuntaje());
    }

    @Test
    void moverFichaCuandoPartidaSigueActivaNoGeneraPartidaFinalizada() {
        Partida partida = new Partida(1L);
        Jugador j1 = new Jugador(10L, "Ale", ColorJugador.ROJO, "avatar1.png");
        partida.agregarJugador(j1);
        partida.setEstadoPartida(EstadoPartida.EN_CURSO);

        Map<Long, Partida> partidas = new HashMap<>();
        partidas.put(1L, partida);

        MediadorServidor mediador = crearMediadorConStubs(partidas, partida, j1, null, 4);

        ResultadoMovimiento resultado = mediador.moverFicha(new SolicitudMoverFichaDTO(1L, 100L), 10L);

        assertNotNull(resultado);
        assertFalse(resultado.partidaFinalizada());
        assertNull(resultado.getPartidaFinalizada());
    }

    private MediadorServidor crearMediadorConStubs(
            Map<Long, Partida> partidas,
            Partida partida,
            Jugador j1,
            Jugador j2,
            int valorUsado
    ) {
        IGestorTurno gestorTurno = new IGestorTurno() {
            @Override
            public boolean esTurnoDelJugador(Partida partida, Long idJugador) {
                return false;
            }

            @Override
            public void validarLanzamiento(Partida p, Long idJugador) {}

            @Override
            public Long obtenerIdJugadorActual(Partida p) {
                return j1.getIdJugador();
            }

            @Override
            public void validarMovimiento(Partida p, Long idJugador) {}
        };

        IGestorDado gestorDado = new IGestorDado() {
            @Override
            public DadoLanzadoDTO lanzarDado(Partida partida) {
                return null;
            }

            @Override
            public List<FichaDTO> obtenerFichasMovibles(Partida partida) {
                return List.of();
            }
        };

        IGestorFichas gestorFichas = new IGestorFichas() {
            @Override
            public void validarMovimiento(Partida p, Long idJugador, Long idFicha) {}

            @Override
            public int moverFicha(Partida p, Long idFicha) {
                return valorUsado;
            }

            @Override
            public FichaIncorporadaDTO incorporarFicha(Partida partida, Long idJugador, Long idFicha) {
                return null;
            }
        };

        IGestorTablero gestorTablero = new IGestorTablero() {
            @Override
            public Map<Long, FichaDTO> obtenerFichas(Partida p) {
                return Map.of();
            }

            @Override
            public List<FichaDTO> compararCambios(Map<Long, FichaDTO> antes, Partida p, Long idFicha) {
                FichaDTO ficha = new FichaDTO(100L, j1.getIdJugador(), ColorJugador.ROJO, EstadoFicha.EN_TABLERO, 10, 12);
                return List.of(ficha);
            }

            @Override
            public List<FichaDTO> obtenerFichasMovibles(Partida p) {
                return List.of();
            }
        };

        IGestorSala gestorSala = null;

        return new MediadorServidor(gestorTurno, gestorDado, gestorFichas, gestorTablero, gestorSala, partidas) {
            @Override
            public ResultadoMovimiento moverFicha(SolicitudMoverFichaDTO solicitud, Long idJugador) {
                // Si no usas un stub de interfaces con métodos distintos, ajusta aquí según las firmas reales de tus gestores
                return super.moverFicha(solicitud, idJugador);
            }
        };
    }

}
