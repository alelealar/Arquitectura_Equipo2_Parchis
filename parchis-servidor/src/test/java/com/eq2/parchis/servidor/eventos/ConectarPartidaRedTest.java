package com.eq2.parchis.servidor.eventos;

import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;
import com.eq2.parchis.comunes.dtos.RespuestaSolicitudDTO;
import com.eq2.parchis.comunes.dtos.SalaDTO;
import com.eq2.parchis.comunes.dtos.SolicitudAnfitrionDTO;
import com.eq2.parchis.comunes.dtos.SolicitudConexionDTO;
import com.eq2.parchis.comunes.dtos.SolicitudLanzarDadoDTO;
import com.eq2.parchis.comunes.eventos.ConectarEvento;
import com.eq2.parchis.comunes.eventos.DadoLanzadoEvento;
import com.eq2.parchis.comunes.eventos.IniciarPartidaEvento;
import com.eq2.parchis.comunes.eventos.LanzamientoRechazadoEvento;
import com.eq2.parchis.comunes.eventos.PartidaIniciadaEvento;
import com.eq2.parchis.comunes.eventos.SolicitarLanzarDadoEvento;
import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.IngresoConfirmadoEvento;
import com.eq2.parchis.comunes.eventos.InicioRechazadoEvento;
import com.eq2.parchis.comunes.eventos.JugadorUnidoEvento;
import com.eq2.parchis.comunes.eventos.ResponderSolicitudEvento;
import com.eq2.parchis.comunes.eventos.SolicitudAnfitrionEvento;
import com.eq2.parchis.comunes.red.ConexionEventos;
import com.eq2.parchis.servidor.bus.BusEventosServidor;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.gestores.GestorDado;
import com.eq2.parchis.servidor.gestores.GestorSala;
import com.eq2.parchis.servidor.gestores.GestorTurno;
import com.eq2.parchis.servidor.mediador.MediadorServidor;
import com.eq2.parchis.servidor.red.ProxyServidor;
import com.eq2.parchis.servidor.red.RegistroConexiones;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;

/** H3: conectar, iniciar y lanzar el dado de punta a punta con el servidor real y dos clientes TCP. */
class ConectarPartidaRedTest {

    private ProxyServidor proxy;
    private Partida partida;
    private RegistroConexiones registro;

    @BeforeEach
    void iniciar() throws IOException {
        BusEventosServidor bus = new BusEventosServidor();
        Map<Long, Partida> partidas = new ConcurrentHashMap<>();
        partida = new Partida(1L);
        partidas.put(1L, partida);
        registro = new RegistroConexiones();
        MediadorServidor mediador = new MediadorServidor(
                new GestorTurno(), new GestorDado(), new GestorSala(partida), partidas);
        new ManejadorEventosServidor(bus, mediador, registro);
        proxy = new ProxyServidor(0, bus);
        proxy.iniciar();
    }

    @AfterEach
    void detener() {
        proxy.detener();
    }

    @Test
    void elAnfitrionAceptaYAmbosQuedanEnLaSala() throws Exception {
        try (ConexionEventos anfitrion = conectar(); ConexionEventos invitado = conectar()) {
            anfitrion.enviar(new ConectarEvento(new SolicitudConexionDTO("Oliver"), null, 0));
            SalaDTO salaAnfitrion = recibir(anfitrion, IngresoConfirmadoEvento.class).getDto();
            assertEquals("Oliver", salaAnfitrion.getAnfitrion().getNombre());

            invitado.enviar(new ConectarEvento(new SolicitudConexionDTO("Vale"), null, 0));
            SolicitudAnfitrionDTO solicitud = recibir(anfitrion, SolicitudAnfitrionEvento.class).getDto();
            assertEquals("Vale", solicitud.getNombreJugador());

            anfitrion.enviar(new ResponderSolicitudEvento(
                    new RespuestaSolicitudDTO(solicitud.getIdSolicitud(), true)));

            SalaDTO salaInvitado = recibir(invitado, IngresoConfirmadoEvento.class).getDto();
            assertEquals("Vale", salaInvitado.getJugadorLocal().getNombre());
            assertEquals("Oliver", salaInvitado.getAnfitrion().getNombre());
            assertEquals(2, salaInvitado.getJugadores().size());

            JugadorUnidoEvento unido = recibir(anfitrion, JugadorUnidoEvento.class);
            assertEquals("Vale", unido.getDto().getNombre());

            assertEquals(2, partida.getJugadores().size());
            // Cada conexión queda asociada a su jugador para las tajadas de juego.
            assertNotNull(registro.obtenerIdJugador(1L));
            assertNotNull(registro.obtenerIdJugador(2L));
        }
    }

    @Test
    void elAnfitrionIniciaYSoloElJugadorEnTurnoLanza() throws Exception {
        try (ConexionEventos anfitrion = conectar(); ConexionEventos invitado = conectar()) {
            entrarALaSala(anfitrion, invitado);

            anfitrion.enviar(new IniciarPartidaEvento());

            PartidaIniciadaDTO inicioAnfitrion = recibir(anfitrion, PartidaIniciadaEvento.class).getDto();
            PartidaIniciadaDTO inicioInvitado = recibir(invitado, PartidaIniciadaEvento.class).getDto();
            assertEquals(1L, inicioAnfitrion.getIdPartida());
            assertEquals(2, inicioInvitado.getJugadores().size());
            Long idOliver = registro.obtenerIdJugador(1L);
            assertEquals(idOliver, inicioAnfitrion.getIdJugadorEnTurno());

            // Vale no tiene el turno: el rechazo le llega solo a ella.
            invitado.enviar(new SolicitarLanzarDadoEvento(new SolicitudLanzarDadoDTO(1L)));
            recibir(invitado, LanzamientoRechazadoEvento.class);

            anfitrion.enviar(new SolicitarLanzarDadoEvento(new SolicitudLanzarDadoDTO(1L)));
            assertEquals(idOliver, recibir(anfitrion, DadoLanzadoEvento.class).getDto().getIdJugador());
            assertEquals(idOliver, recibir(invitado, DadoLanzadoEvento.class).getDto().getIdJugador());
        }
    }

    @Test
    void unInvitadoNoPuedeIniciarLaPartida() throws Exception {
        try (ConexionEventos anfitrion = conectar(); ConexionEventos invitado = conectar()) {
            entrarALaSala(anfitrion, invitado);

            invitado.enviar(new IniciarPartidaEvento());

            assertNotNull(recibir(invitado, InicioRechazadoEvento.class).getMotivo());
        }
    }

    // Oliver entra como anfitrión y acepta a Vale.
    private static void entrarALaSala(ConexionEventos anfitrion, ConexionEventos invitado) throws IOException {
        anfitrion.enviar(new ConectarEvento(new SolicitudConexionDTO("Oliver"), null, 0));
        recibir(anfitrion, IngresoConfirmadoEvento.class);
        invitado.enviar(new ConectarEvento(new SolicitudConexionDTO("Vale"), null, 0));
        long idSolicitud = recibir(anfitrion, SolicitudAnfitrionEvento.class).getDto().getIdSolicitud();
        anfitrion.enviar(new ResponderSolicitudEvento(new RespuestaSolicitudDTO(idSolicitud, true)));
        recibir(invitado, IngresoConfirmadoEvento.class);
        recibir(anfitrion, JugadorUnidoEvento.class);
    }

    private ConexionEventos conectar() throws IOException {
        return new ConexionEventos(new Socket("localhost", proxy.getPuerto()));
    }

    private static <T extends Evento> T recibir(ConexionEventos conexion, Class<T> tipo) throws IOException {
        Evento evento = conexion.recibir();
        assertInstanceOf(tipo, evento);
        return tipo.cast(evento);
    }
}
