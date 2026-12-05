package com.eq2.parchis.cliente.modelo;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.EntradaRankingDTO;
import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;
import com.eq2.parchis.comunes.dtos.PartidaFinalizadaDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModeloClienteTest {

    private static final Long ID_PARTIDA = 1L;
    private static final Long ID_JUGADOR_LOCAL = 10L;
    private static final Long ID_JUGADOR_RIVAL = 20L;

    private ModeloCliente modelo;
    private List<TipoActualizacionModelo> notificaciones;

    @BeforeEach
    void setUp() {
        modelo = new ModeloCliente(ID_PARTIDA, ID_JUGADOR_LOCAL, ID_JUGADOR_LOCAL);
        notificaciones = new ArrayList<>();
        modelo.agregarObserver(tipo -> notificaciones.add(tipo));
    }

    @Test
    void finalizarPartidaMarcaEstadoLimpiaFichasMoviblesYNotifica() {
        FichaDTO fichaMovible = new FichaDTO(
                100L, ID_JUGADOR_LOCAL, ColorJugador.ROJO, EstadoFicha.EN_TABLERO, 15, 0
        );
        modelo.actualizarDado(new DadoLanzadoDTO(
                ID_PARTIDA, ID_JUGADOR_LOCAL, 4, List.of(fichaMovible)
        ));
        assertFalse(modelo.getFichasMovibles().isEmpty());

        List<EntradaRankingDTO> ranking = List.of(
                new EntradaRankingDTO(ID_JUGADOR_LOCAL, "Jugador 1", "ROJO", 150, 1),
                new EntradaRankingDTO(ID_JUGADOR_RIVAL, "Jugador 2", "AZUL", 90, 2)
        );
        PartidaFinalizadaDTO dto = new PartidaFinalizadaDTO(
                ID_PARTIDA, ID_JUGADOR_LOCAL, "Jugador 1", ranking
        );

        modelo.finalizarPartida(dto);

        assertTrue(modelo.isPartidaFinalizada());
        assertEquals(dto, modelo.getResultadoFinalPartida());
        assertEquals("Jugador 1", modelo.getResultadoFinalPartida().getNombreGanador());
        assertEquals(2, modelo.getResultadoFinalPartida().getRanking().size());
        assertTrue(modelo.getFichasMovibles().isEmpty());
        assertEquals(TipoActualizacionModelo.PARTIDA_FINALIZADA, notificaciones.get(notificaciones.size() - 1));
    }

    @Test
    void finalizarPartidaIgnoraOtraPartida() {
        PartidaFinalizadaDTO dtoOtraPartida = new PartidaFinalizadaDTO(
                999L, ID_JUGADOR_RIVAL, "Jugador 2", List.of()
        );

        modelo.finalizarPartida(dtoOtraPartida);

        assertFalse(modelo.isPartidaFinalizada());
        assertNull(modelo.getResultadoFinalPartida());
        assertTrue(notificaciones.isEmpty());
    }

    @Test
    void actualizarFichasRegistraBonoDeCapturaPendiente() {
        FichaDTO fichaMovida = new FichaDTO(
                100L, ID_JUGADOR_LOCAL, ColorJugador.ROJO, EstadoFicha.EN_TABLERO, 22, 0
        );
        FichaMovidaDTO dto = new FichaMovidaDTO(
                ID_PARTIDA,
                ID_JUGADOR_LOCAL,
                100L,
                5,
                List.of(fichaMovida),
                List.of(fichaMovida),
                true,
                200L,
                true,
                20,
                false
        );

        modelo.actualizarFichas(dto);

        assertTrue(modelo.isBonoCapturaPendiente());
        assertEquals(20, modelo.getValorBonoCaptura());
    }
}