package com.eq2.parchis.cliente.control;

import com.eq2.parchis.cliente.bus.BusEventosCliente;
import com.eq2.parchis.cliente.eventos.ManejadorEventosCliente;
import com.eq2.parchis.cliente.modelo.EstadoConexion;
import com.eq2.parchis.cliente.modelo.ModeloCliente;
import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;
import com.eq2.parchis.comunes.dtos.SalaDTO;
import com.eq2.parchis.comunes.dtos.SolicitudAnfitrionDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.eventos.ConectarEvento;
import com.eq2.parchis.comunes.eventos.DadoLanzadoEvento;
import com.eq2.parchis.comunes.eventos.IniciarPartidaEvento;
import com.eq2.parchis.comunes.eventos.InicioRechazadoEvento;
import com.eq2.parchis.comunes.eventos.PartidaIniciadaEvento;
import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.IngresoConfirmadoEvento;
import com.eq2.parchis.comunes.eventos.JugadorUnidoEvento;
import com.eq2.parchis.comunes.eventos.ResponderSolicitudEvento;
import com.eq2.parchis.comunes.eventos.SolicitudAnfitrionEvento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** H3: el recorrido del cliente en la sala, del bus hasta el modelo, sin red. */
class ControlConexionTest {

    private static final JugadorDTO OLIVER = new JugadorDTO(1L, "Oliver", ColorJugador.ROJO);
    private static final JugadorDTO VALE = new JugadorDTO(2L, "Vale", ColorJugador.AZUL);

    private BusEventosCliente bus;
    private ModeloCliente modelo;
    private ControlConexion control;
    private final BlockingQueue<Evento> publicados = new LinkedBlockingQueue<>();

    @BeforeEach
    void preparar() {
        bus = new BusEventosCliente();
        modelo = new ModeloCliente();
        control = new ControlConexion(modelo, bus);
        new ManejadorEventosCliente(new ControlPartida(modelo, bus), control, bus);
        bus.suscribir(ConectarEvento.class, publicados::add);
        bus.suscribir(ResponderSolicitudEvento.class, publicados::add);
        bus.suscribir(IniciarPartidaEvento.class, publicados::add);
    }

    @Test
    void conectarPublicaLaSolicitudYEsperaConfirmacion() throws Exception {
        control.solicitarConexion("Oliver", "localhost", 5000);

        Evento evento = publicados.poll(2, TimeUnit.SECONDS);
        ConectarEvento conectar = assertInstanceOf(ConectarEvento.class, evento);
        assertEquals("Oliver", conectar.getDto().getNombre());
        assertEquals("localhost", conectar.getHost());
        assertEquals(EstadoConexion.ESPERANDO_CONFIRMACION, modelo.getEstadoConexion());
    }

    @Test
    void elIngresoConfirmadoDejaAlJugadorEnLaSala() throws Exception {
        bus.publicar(new IngresoConfirmadoEvento(new SalaDTO(1L, OLIVER, OLIVER, List.of(OLIVER)), 1L));
        esperarEDT();

        assertEquals(EstadoConexion.EN_SALA, modelo.getEstadoConexion());
        assertTrue(modelo.esAnfitrion());
        assertEquals(List.of(OLIVER), modelo.getJugadores());
    }

    @Test
    void elAnfitrionVeLaSolicitudYAlAceptarlaSeEnvia() throws Exception {
        bus.publicar(new IngresoConfirmadoEvento(new SalaDTO(1L, OLIVER, OLIVER, List.of(OLIVER)), 1L));
        bus.publicar(new SolicitudAnfitrionEvento(new SolicitudAnfitrionDTO(7L, "Vale"), 1L));
        esperarEDT();
        assertEquals(1, modelo.getSolicitudesEntrantes().size());

        control.responderSolicitud(7L, true);

        ResponderSolicitudEvento respuesta =
                assertInstanceOf(ResponderSolicitudEvento.class, publicados.poll(2, TimeUnit.SECONDS));
        assertEquals(7L, respuesta.getDto().getIdSolicitud());
        assertTrue(respuesta.getDto().isAceptada());
        assertTrue(modelo.getSolicitudesEntrantes().isEmpty());
    }

    @Test
    void unJugadorUnidoSeAgregaUnaSolaVez() throws Exception {
        bus.publicar(new IngresoConfirmadoEvento(new SalaDTO(1L, OLIVER, OLIVER, List.of(OLIVER)), 1L));
        bus.publicar(new JugadorUnidoEvento(VALE, 1L));
        bus.publicar(new JugadorUnidoEvento(VALE, 1L));
        esperarEDT();

        assertEquals(List.of(OLIVER, VALE), modelo.getJugadores());
    }

    @Test
    void alSerAdmitidoElModeloConoceSuPartidaYSuId() throws Exception {
        bus.publicar(new IngresoConfirmadoEvento(new SalaDTO(1L, VALE, OLIVER, List.of(OLIVER, VALE)), 2L));
        esperarEDT();

        assertEquals(1L, modelo.getIdPartida());
        assertEquals(2L, modelo.getIdJugadorLocal());
        assertFalse(modelo.esAnfitrion());
    }

    @Test
    void elAnfitrionIniciaSoloConDosJugadores() throws Exception {
        bus.publicar(new IngresoConfirmadoEvento(new SalaDTO(1L, OLIVER, OLIVER, List.of(OLIVER)), 1L));
        esperarEDT();
        assertFalse(modelo.puedeIniciarPartida());

        bus.publicar(new JugadorUnidoEvento(VALE, 1L));
        esperarEDT();
        assertTrue(modelo.puedeIniciarPartida());

        control.iniciarPartida();
        assertInstanceOf(IniciarPartidaEvento.class, publicados.poll(2, TimeUnit.SECONDS));
    }

    @Test
    void alIniciarLaPartidaElTurnoYElDadoUsanLosIdsDeLaSala() throws Exception {
        bus.publicar(new IngresoConfirmadoEvento(new SalaDTO(1L, OLIVER, OLIVER, List.of(OLIVER)), 1L));
        bus.publicar(new PartidaIniciadaEvento(new PartidaIniciadaDTO(1L, List.of(OLIVER, VALE), 1L), 1L));
        esperarEDT();

        assertEquals(EstadoConexion.EN_PARTIDA, modelo.getEstadoConexion());
        assertTrue(modelo.esMiTurno());
        assertTrue(modelo.puedeLanzarDado());

        bus.publicar(new DadoLanzadoEvento(new DadoLanzadoDTO(1L, 1L, 4, List.of())));
        esperarEDT();
        assertEquals(4, modelo.getResultadoDado());
    }

    @Test
    void unInicioRechazadoQuedaComoMensaje() throws Exception {
        bus.publicar(new IngresoConfirmadoEvento(new SalaDTO(1L, OLIVER, OLIVER, List.of(OLIVER)), 1L));
        bus.publicar(new InicioRechazadoEvento("Se requieren entre 2 y 4 jugadores", 1L));
        esperarEDT();

        assertEquals("Se requieren entre 2 y 4 jugadores", modelo.getMensajeError());
        assertEquals(EstadoConexion.EN_SALA, modelo.getEstadoConexion());
    }

    // Las actualizaciones del modelo se encolan en el hilo de Swing.
    private static void esperarEDT() throws Exception {
        SwingUtilities.invokeAndWait(() -> { });
    }
}
