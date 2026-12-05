package com.eq2.parchis.servidor.eventos;

import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.dtos.PartidaFinalizadaDTO;
import com.eq2.parchis.comunes.dtos.SolicitudMoverFichaDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.comunes.enums.EstadoPartida;
import com.eq2.parchis.comunes.eventos.PartidaFinalizadaEvento;
import com.eq2.parchis.comunes.eventos.SolicitarMoverFichaEvento;
import com.eq2.parchis.servidor.bus.BusEventosServidor;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.gestores.*;
import com.eq2.parchis.servidor.mediador.MediadorServidor;
import com.eq2.parchis.servidor.red.RegistroConexiones;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PartidaFinalizadaRedTest {

    @Test
    void solicitarMoverFichaCuandoPartidaFinalizaPublicaPartidaFinalizadaEventoEnBus() {
        BusEventosServidor bus = new BusEventosServidor();
        RegistroConexiones registroConexiones = new RegistroConexiones();

        Partida partida = new Partida(1L);
        Jugador j1 = new Jugador(10L, "Ale", ColorJugador.ROJO, "avatar1.png");
        Jugador j2 = new Jugador(20L, "Rival", ColorJugador.AZUL, "avatar2.png");
        partida.agregarJugador(j1);
        partida.agregarJugador(j2);
        partida.iniciarPartida();

        // Simulamos que todas las fichas de Ale llegaron a la meta
        j1.getFichas().forEach(f -> f.setEstadoFicha(EstadoFicha.EN_META));

        long idConexionAle = 100L;
        registroConexiones.registrarJugador(idConexionAle, j1.getIdJugador());

        Map<Long, Partida> partidas = new HashMap<>();
        partidas.put(1L, partida);

        MediadorServidor mediador = crearMediadorConStubs(partidas, j1);
        new ManejadorEventosServidor(bus, mediador, registroConexiones);

        List<PartidaFinalizadaEvento> eventosRecibidos = new ArrayList<>();
        bus.suscribir(PartidaFinalizadaEvento.class, evento -> {
            if (evento instanceof PartidaFinalizadaEvento pfe) {
                eventosRecibidos.add(pfe);
            }
        });

        Long idFichaMovida = j1.getFichas().get(0).getIdFicha();
        SolicitarMoverFichaEvento solicitud = new SolicitarMoverFichaEvento(
                new SolicitudMoverFichaDTO(1L, idFichaMovida)
        );
        solicitud.setIdConexionOrigen(idConexionAle);

        bus.publicar(solicitud);

        assertEquals(1, eventosRecibidos.size());
        PartidaFinalizadaDTO dto = eventosRecibidos.get(0).getDto();
        assertNotNull(dto);
        assertEquals(1L, dto.getIdPartida());
        assertEquals(10L, dto.getIdGanador());
        assertEquals("Ale", dto.getNombreGanador());
        assertEquals(2, dto.getRanking().size());
        assertEquals(1, dto.getRanking().get(0).getPosicion());
        assertEquals(400, dto.getRanking().get(0).getPuntaje());
        assertEquals(2, dto.getRanking().get(1).getPosicion());
        assertEquals(0, dto.getRanking().get(1).getPuntaje());
    }

    private MediadorServidor crearMediadorConStubs(Map<Long, Partida> partidas, Jugador j1) {
        IGestorTurno gestorTurno = new IGestorTurno() {
            @Override
            public void validarLanzamiento(Partida p, Long idJugador) {}

            @Override
            public Long obtenerIdJugadorActual(Partida p) {
                return j1.getIdJugador();
            }

            @Override
            public void validarMovimiento(Partida p, Long idJugador) {}

            @Override
            public boolean esTurnoDelJugador(Partida p, Long idJugador) {
                return true;
            }
        };

        IGestorDado gestorDado = new IGestorDado() {
            @Override
            public com.eq2.parchis.comunes.dtos.DadoLanzadoDTO lanzarDado(Partida p) {
                return null;
            }

            @Override
            public List<FichaDTO> obtenerFichasMovibles(Partida p) {
                return List.of();
            }
        };

        IGestorFichas gestorFichas = new IGestorFichas() {
            @Override
            public void validarMovimiento(Partida p, Long idJugador, Long idFicha) {}

            @Override
            public int moverFicha(Partida p, Long idFicha) {
                p.setEstadoPartida(EstadoPartida.FINALIZADA);
                return 6;
            }

            @Override
            public com.eq2.parchis.comunes.dtos.FichaIncorporadaDTO incorporarFicha(Partida p, Long idJugador, Long idFicha) {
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
                Long idFichaActual = j1.getFichas().get(0).getIdFicha();
                FichaDTO ficha = new FichaDTO(idFichaActual, j1.getIdJugador(), ColorJugador.ROJO, EstadoFicha.EN_META, 68, null);
                return List.of(ficha);
            }

            @Override
            public List<FichaDTO> obtenerFichasMovibles(Partida p) {
                return List.of();
            }
        };

        return new MediadorServidor(gestorTurno, gestorDado, gestorFichas, gestorTablero, null, partidas);
    }
}