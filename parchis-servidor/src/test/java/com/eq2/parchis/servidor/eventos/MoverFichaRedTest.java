package com.eq2.parchis.servidor.eventos;

import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;
import com.eq2.parchis.comunes.dtos.MovimientoRechazadoDTO;
import com.eq2.parchis.comunes.dtos.SolicitudLanzarDadoDTO;
import com.eq2.parchis.comunes.dtos.SolicitudMoverFichaDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.eventos.DadoLanzadoEvento;
import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.FichaMovidaEvento;
import com.eq2.parchis.comunes.eventos.MovimientoRechazadoEvento;
import com.eq2.parchis.comunes.eventos.SolicitarLanzarDadoEvento;
import com.eq2.parchis.comunes.eventos.SolicitarMoverFichaEvento;
import com.eq2.parchis.comunes.eventos.TurnoCambiadoEvento;
import com.eq2.parchis.comunes.red.ConexionEventos;
import com.eq2.parchis.servidor.bus.BusEventosServidor;
import com.eq2.parchis.servidor.dominio.ConfiguracionPartida;
import com.eq2.parchis.servidor.dominio.Ficha;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.gestores.GestorDado;
import com.eq2.parchis.servidor.gestores.GestorFichas;
import com.eq2.parchis.servidor.gestores.GestorTablero;
import com.eq2.parchis.servidor.gestores.GestorTurno;
import com.eq2.parchis.servidor.mediador.MediadorServidor;
import com.eq2.parchis.servidor.red.ProxyServidor;
import com.eq2.parchis.servidor.red.RegistroConexiones;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

import static com.eq2.parchis.servidor.TableroDePrueba.colocarFicha;
import static org.junit.jupiter.api.Assertions.*;

/** Mover una ficha de punta a punta con el servidor real y dos clientes TCP. */
class MoverFichaRedTest {

    private final ConcurrentLinkedDeque<Integer> dados = new ConcurrentLinkedDeque<>();
    private ProxyServidor proxy;
    private Ficha fichaOliver;
    private Ficha fichaVale;

    @BeforeEach
    void iniciar() throws IOException {
        Jugador oliver = new Jugador(101L, "Oliver", ColorJugador.ROJO, null);
        Jugador vale = new Jugador(102L, "Vale", ColorJugador.AZUL, null);
        Partida partida = new Partida(1L, List.of(oliver, vale), new ConfiguracionPartida(), dados::poll);
        partida.iniciarPartida();
        fichaOliver = oliver.getFichas().get(0);
        colocarFicha(partida, fichaOliver, 0);
        fichaVale = vale.getFichas().get(0);
        colocarFicha(partida, fichaVale, 0);

        Map<Long, Partida> partidas = new ConcurrentHashMap<>();
        partidas.put(1L, partida);
        RegistroConexiones registro = new RegistroConexiones();
        registro.registrarJugador(1L, 101L);
        registro.registrarJugador(2L, 102L);
        BusEventosServidor bus = new BusEventosServidor();
        MediadorServidor mediador = new MediadorServidor(new GestorTurno(), new GestorDado(),
                new GestorFichas(), new GestorTablero(), null, partidas);
        new ManejadorEventosServidor(bus, mediador, registro);
        proxy = new ProxyServidor(0, bus);
        proxy.iniciar();
    }

    @AfterEach
    void detener() {
        proxy.detener();
    }

    @Test
    void elJugadorEnTurnoMueveYAmbosVenLaFichaYElCambioDeTurno() throws Exception {
        try (ConexionEventos oliver = conectar(); ConexionEventos vale = conectar()) {
            int origen = fichaOliver.getCasillaActual().getNumeroCasilla();
            lanzar(oliver, vale, 4);

            oliver.enviar(new SolicitarMoverFichaEvento(new SolicitudMoverFichaDTO(1L, fichaOliver.getIdFicha())));

            for (ConexionEventos cliente : List.of(oliver, vale)) {
                FichaMovidaDTO movida = recibir(cliente, FichaMovidaEvento.class).getDto();
                assertEquals(101L, movida.getIdJugador());
                assertEquals(4, movida.getValorUsado());
                FichaDTO ficha = movida.getFichasCambiadas().get(0);
                assertEquals(fichaOliver.getIdFicha(), ficha.getIdFicha());
                assertEquals(origen + 4, ficha.getNumeroCasilla());
                assertTrue(movida.getFichasMovibles().isEmpty());
                assertEquals(102L, recibir(cliente, TurnoCambiadoEvento.class).getDto().getIdJugadorActual());
            }
        }
    }

    @Test
    void conUnSeisMueveYVuelveALanzar() throws Exception {
        try (ConexionEventos oliver = conectar(); ConexionEventos vale = conectar()) {
            lanzar(oliver, vale, 6);

            oliver.enviar(new SolicitarMoverFichaEvento(new SolicitudMoverFichaDTO(1L, fichaOliver.getIdFicha())));
            recibir(oliver, FichaMovidaEvento.class);
            recibir(vale, FichaMovidaEvento.class);

            // Sin cambio de turno: lo siguiente que llega es su nueva tirada.
            lanzar(oliver, vale, 2);
        }
    }

    @Test
    void sinLanzarElDadoSoloElSolicitanteRecibeElRechazo() throws Exception {
        try (ConexionEventos oliver = conectar(); ConexionEventos vale = conectar()) {
            oliver.enviar(new SolicitarMoverFichaEvento(new SolicitudMoverFichaDTO(1L, fichaOliver.getIdFicha())));

            MovimientoRechazadoDTO rechazo = recibir(oliver, MovimientoRechazadoEvento.class).getDto();
            assertEquals(1L, rechazo.getIdPartida());
            assertEquals(fichaOliver.getIdFicha(), rechazo.getIdFicha());
            assertEquals("No tienes movimientos pendientes; primero lanza el dado.", rechazo.getMotivo());

            // Vale no recibió el rechazo: lo siguiente que le llega es la tirada.
            lanzar(oliver, vale, 4);
        }
    }

    @Test
    void conUnaFichaAjenaSeRechazaYLuegoPuedeMoverLaSuya() throws Exception {
        try (ConexionEventos oliver = conectar(); ConexionEventos vale = conectar()) {
            lanzar(oliver, vale, 4);

            oliver.enviar(new SolicitarMoverFichaEvento(new SolicitudMoverFichaDTO(1L, fichaVale.getIdFicha())));
            assertEquals("La ficha no es tuya.", recibir(oliver, MovimientoRechazadoEvento.class).getDto().getMotivo());

            // El movimiento pendiente sigue ahí.
            oliver.enviar(new SolicitarMoverFichaEvento(new SolicitudMoverFichaDTO(1L, fichaOliver.getIdFicha())));
            recibir(oliver, FichaMovidaEvento.class);
            recibir(vale, FichaMovidaEvento.class);
        }
    }

    @Test
    void fueraDeTurnoSeRechaza() throws Exception {
        try (ConexionEventos oliver = conectar(); ConexionEventos vale = conectar()) {
            lanzar(oliver, vale, 4);

            vale.enviar(new SolicitarMoverFichaEvento(new SolicitudMoverFichaDTO(1L, fichaVale.getIdFicha())));
            assertEquals("No es el turno del jugador.",
                    recibir(vale, MovimientoRechazadoEvento.class).getDto().getMotivo());

            // Oliver no recibió el rechazo: lo siguiente que le llega es su movimiento.
            oliver.enviar(new SolicitarMoverFichaEvento(new SolicitudMoverFichaDTO(1L, fichaOliver.getIdFicha())));
            recibir(oliver, FichaMovidaEvento.class);
        }
    }

    // Oliver lanza con un valor fijo y los dos reciben el resultado.
    private void lanzar(ConexionEventos oliver, ConexionEventos vale, int valor) throws IOException {
        dados.add(valor);
        oliver.enviar(new SolicitarLanzarDadoEvento(new SolicitudLanzarDadoDTO(1L)));
        assertEquals(valor, recibir(oliver, DadoLanzadoEvento.class).getDto().getResultadoDado());
        assertEquals(valor, recibir(vale, DadoLanzadoEvento.class).getDto().getResultadoDado());
    }

    // Las conexiones reciben ids en orden: la primera es Oliver (1) y la segunda Vale (2).
    private ConexionEventos conectar() throws IOException {
        return new ConexionEventos(new Socket("localhost", proxy.getPuerto()));
    }

    private static <T extends Evento> T recibir(ConexionEventos conexion, Class<T> tipo) throws IOException {
        Evento evento = conexion.recibir();
        assertInstanceOf(tipo, evento);
        return tipo.cast(evento);
    }
}
