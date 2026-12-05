package com.eq2.parchis.cliente.control;

import com.eq2.parchis.cliente.bus.BusEventosCliente;
import com.eq2.parchis.cliente.eventos.ManejadorEventosCliente;
import com.eq2.parchis.cliente.modelo.ModeloCliente;
import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;
import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.dtos.MovimientoRechazadoDTO;
import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;
import com.eq2.parchis.comunes.dtos.PenalizacionDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;
import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.FichaMovidaEvento;
import com.eq2.parchis.comunes.eventos.MovimientoRechazadoEvento;
import com.eq2.parchis.comunes.eventos.PenalizacionEvento;
import com.eq2.parchis.comunes.eventos.SolicitarMoverFichaEvento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** Mover fichas en el cliente: del botón al bus, y del bus al modelo, sin red. */
class ControlPartidaFichasTest {

    private static final FichaDTO EN_SALIDA = new FichaDTO(1L, 101L, ColorJugador.ROJO, EstadoFicha.EN_TABLERO, 0, 5);
    private static final FichaDTO AVANZADA = new FichaDTO(1L, 101L, ColorJugador.ROJO, EstadoFicha.EN_TABLERO, 4, 9);
    private static final FichaDTO EN_BASE = new FichaDTO(2L, 102L, ColorJugador.AZUL, EstadoFicha.EN_BASE, 0, null);

    private BusEventosCliente bus;
    private ModeloCliente modelo;
    private ControlPartida control;
    private final BlockingQueue<Evento> publicados = new LinkedBlockingQueue<>();
    private final List<TipoActualizacionModelo> avisos = new ArrayList<>();

    @BeforeEach
    void preparar() {
        bus = new BusEventosCliente();
        modelo = new ModeloCliente(1L, 101L, 101L);
        control = new ControlPartida(modelo, bus);
        new ManejadorEventosCliente(control, bus);
        bus.suscribir(SolicitarMoverFichaEvento.class, publicados::add);
        modelo.agregarObserver(avisos::add);
    }

    @Test
    void elegirUnaFichaPublicaLaSolicitud() throws Exception {
        control.solicitarMoverFicha(1L);

        SolicitarMoverFichaEvento evento = (SolicitarMoverFichaEvento) publicados.poll(2, TimeUnit.SECONDS);
        assertNotNull(evento);
        assertEquals(1L, evento.getDto().getIdPartida());
        assertEquals(1L, evento.getDto().getIdFicha());
    }

    @Test
    void alIniciarElModeloConoceTodasLasFichas() {
        modelo.iniciarPartida(new PartidaIniciadaDTO(1L, List.of(new JugadorDTO(101L, "Oliver", ColorJugador.ROJO)),
                101L, List.of(EN_SALIDA, EN_BASE)));

        assertEquals(List.of(EN_SALIDA, EN_BASE), modelo.getFichas());
    }

    @Test
    void unaFichaMovidaActualizaSuPosicionYLasMovibles() throws Exception {
        modelo.iniciarPartida(new PartidaIniciadaDTO(1L, List.of(), 101L, List.of(EN_SALIDA, EN_BASE)));

        bus.publicar(new FichaMovidaEvento(new FichaMovidaDTO(1L, 101L, 1L, 4, List.of(AVANZADA), List.of())));
        esperarEDT();

        assertEquals(List.of(AVANZADA, EN_BASE), modelo.getFichas());
        assertTrue(modelo.getFichasMovibles().isEmpty());
        assertEquals(4, modelo.getUltimoMovimiento().getValorUsado());
        assertTrue(avisos.contains(TipoActualizacionModelo.FICHA_MOVIDA));
    }

    @Test
    void seIgnoraUnMovimientoDeOtraPartida() throws Exception {
        bus.publicar(new FichaMovidaEvento(new FichaMovidaDTO(9L, 101L, 1L, 4, List.of(AVANZADA), List.of())));
        esperarEDT();

        assertTrue(modelo.getFichas().isEmpty());
        assertFalse(avisos.contains(TipoActualizacionModelo.FICHA_MOVIDA));
    }

    @Test
    void laPenalizacionRegresaLaFichaALaBase() throws Exception {
        modelo.iniciarPartida(new PartidaIniciadaDTO(1L, List.of(), 101L, List.of(AVANZADA)));
        FichaDTO castigada = new FichaDTO(1L, 101L, ColorJugador.ROJO, EstadoFicha.EN_BASE, 0, null);

        bus.publicar(new PenalizacionEvento(new PenalizacionDTO(1L, 101L, castigada, "Tres seises.")));
        esperarEDT();

        assertEquals(EstadoFicha.EN_BASE, modelo.getFichas().get(0).getEstado());
    }

    @Test
    void unRechazoGuardaElMotivoSinQuitarLasFichasMovibles() throws Exception {
        bus.publicar(new FichaMovidaEvento(new FichaMovidaDTO(1L, 101L, 1L, 6, List.of(AVANZADA), List.of(AVANZADA))));
        bus.publicar(new MovimientoRechazadoEvento(
                new MovimientoRechazadoDTO(1L, 1L, "Hay una barrera en el camino."), 1L));
        esperarEDT();

        assertEquals("Hay una barrera en el camino.", modelo.getUltimoError());
        assertEquals(List.of(AVANZADA), modelo.getFichasMovibles());
        assertTrue(avisos.contains(TipoActualizacionModelo.MOVIMIENTO_RECHAZADO));
    }

    @Test
    void seIgnoraUnRechazoDeOtraPartida() throws Exception {
        bus.publicar(new MovimientoRechazadoEvento(new MovimientoRechazadoDTO(9L, 1L, "La ficha no es tuya."), 1L));
        esperarEDT();

        assertNull(modelo.getUltimoError());
        assertFalse(avisos.contains(TipoActualizacionModelo.MOVIMIENTO_RECHAZADO));
    }

    // Las actualizaciones del modelo se encolan en el hilo de Swing.
    private static void esperarEDT() throws Exception {
        SwingUtilities.invokeAndWait(() -> { });
    }
}
