package com.eq2.parchis.comunes.bus;

import com.eq2.parchis.comunes.eventos.Evento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BusEventosBaseTest {

    static class EventoA extends Evento { }
    static class EventoB extends Evento { }
    static class EventoHijoA extends EventoA { }

    static class Bus extends BusEventosBase { }

    /** Suscriptor que guarda lo que recibe. */
    static class Registro implements ISubscriptor {
        final List<Evento> recibidos = Collections.synchronizedList(new ArrayList<>());

        @Override
        public void manejar(Evento evento) {
            recibidos.add(evento);
        }
    }

    private Bus bus;
    private Registro registro;

    @BeforeEach
    void preparar() {
        bus = new Bus();
        registro = new Registro();
    }

    @Test
    void entregaSoloLosTiposSuscritos() {
        bus.suscribir(EventoA.class, registro);
        EventoA a = new EventoA();

        bus.publicar(a);
        bus.publicar(new EventoB());

        assertEquals(1, registro.recibidos.size());
        assertSame(a, registro.recibidos.get(0));
    }

    @Test
    void suscribirseAlPadreRecibeLosSubtipos() {
        bus.suscribir(EventoA.class, registro);

        bus.publicar(new EventoHijoA());

        assertEquals(1, registro.recibidos.size());
    }

    @Test
    void suscribirseATodosConEvento() {
        bus.suscribir(Evento.class, registro);

        bus.publicar(new EventoA());
        bus.publicar(new EventoB());

        assertEquals(2, registro.recibidos.size());
    }

    @Test
    void noEntregaDosVecesAlMismoSuscriptor() {
        bus.suscribir(EventoA.class, registro);
        bus.suscribir(EventoA.class, registro);
        bus.suscribir(EventoHijoA.class, registro);

        bus.publicar(new EventoHijoA());

        assertEquals(1, registro.recibidos.size());
    }

    @Test
    void desuscribirDetieneLaEntrega() {
        bus.suscribir(EventoA.class, registro);
        bus.desuscribir(EventoA.class, registro);

        bus.publicar(new EventoA());

        assertTrue(registro.recibidos.isEmpty());
    }

    @Test
    void unSuscriptorConErrorNoAfectaALosDemas() {
        bus.suscribir(EventoA.class, e -> { throw new IllegalStateException("falla simulada"); });
        bus.suscribir(EventoA.class, registro);

        bus.publicar(new EventoA());

        assertEquals(1, registro.recibidos.size());
    }

    @Test
    void rechazaArgumentosNulos() {
        assertThrows(NullPointerException.class, () -> bus.publicar(null));
        assertThrows(NullPointerException.class, () -> bus.suscribir(null, registro));
        assertThrows(NullPointerException.class, () -> bus.suscribir(EventoA.class, null));
    }

    @Test
    void permiteSuscribirseMientrasSePublica() {
        // Un suscriptor que agrega a otro al recibir el evento no debe romper la entrega
        bus.suscribir(EventoA.class, e -> bus.suscribir(EventoA.class, registro));

        bus.publicar(new EventoA());
        bus.publicar(new EventoA());

        assertEquals(1, registro.recibidos.size());
    }

    @Test
    void soportaPublicacionesConcurrentes() throws InterruptedException {
        AtomicInteger contador = new AtomicInteger();
        bus.suscribir(EventoA.class, e -> contador.incrementAndGet());
        int hilos = 8;
        int porHilo = 1_000;
        ExecutorService ejecutor = Executors.newFixedThreadPool(hilos);
        CountDownLatch inicio = new CountDownLatch(1);

        for (int i = 0; i < hilos; i++) {
            ejecutor.submit(() -> {
                inicio.await();
                for (int j = 0; j < porHilo; j++) {
                    bus.publicar(new EventoA());
                }
                return null;
            });
        }
        inicio.countDown();
        ejecutor.shutdown();

        assertTrue(ejecutor.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(hilos * porHilo, contador.get());
    }
}
