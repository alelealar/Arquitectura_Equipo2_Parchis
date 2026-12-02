package com.eq2.parchis.cliente.red;

import com.eq2.parchis.cliente.bus.BusEventosCliente;
import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.EventoDeCliente;
import com.eq2.parchis.comunes.eventos.EventoDeServidor;
import com.eq2.parchis.comunes.red.ConexionEventos;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Prueba el ProxyCliente contra un servidor TCP simulado con el mismo protocolo. */
class ProxyClienteTest {

    static class SolicitudEvento extends EventoDeCliente { }
    static class RespuestaEvento extends EventoDeServidor { }

    private BusEventosCliente bus;
    private ProxyCliente proxy;
    private ServerSocket servidor;
    private ConexionEventos ladoServidor;
    private final BlockingQueue<Evento> recibidosEnBus = new LinkedBlockingQueue<>();

    @BeforeEach
    void iniciar() throws Exception {
        bus = new BusEventosCliente();
        bus.suscribir(RespuestaEvento.class, recibidosEnBus::add);
        proxy = new ProxyCliente(bus);
        servidor = new ServerSocket(0);

        CompletableFuture<ConexionEventos> aceptada = CompletableFuture.supplyAsync(() -> {
            try {
                return new ConexionEventos(servidor.accept());
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        });
        proxy.conectar("localhost", servidor.getLocalPort());
        ladoServidor = aceptada.get(2, TimeUnit.SECONDS);
    }

    @AfterEach
    void detener() throws IOException {
        proxy.desconectar();
        ladoServidor.close();
        servidor.close();
    }

    @Test
    void enviaAlServidorLosEventosDeClientePublicadosEnElBus() throws Exception {
        bus.publicar(new SolicitudEvento());

        assertInstanceOf(SolicitudEvento.class, ladoServidor.recibir());
    }

    @Test
    void publicaEnElBusLoQueLlegaDelServidor() throws Exception {
        ladoServidor.enviar(new RespuestaEvento());

        assertInstanceOf(RespuestaEvento.class, recibidosEnBus.poll(2, TimeUnit.SECONDS));
    }

    @Test
    void noReenviaAlServidorLoQueRecibe() throws Exception {
        ladoServidor.enviar(new RespuestaEvento());
        recibidosEnBus.poll(2, TimeUnit.SECONDS);

        assertNull(recibirConEspera(ladoServidor), "el proxy no debe hacer eco");
    }

    @Test
    void detectaCuandoElServidorCierraLaConexion() throws Exception {
        assertTrue(proxy.estaConectado());

        ladoServidor.close();

        long limite = System.currentTimeMillis() + 2000;
        while (proxy.estaConectado() && System.currentTimeMillis() < limite) {
            Thread.sleep(10);
        }
        assertFalse(proxy.estaConectado());
    }

    @Test
    void noPermiteEnviarSinConexion() {
        proxy.desconectar();

        assertThrows(IllegalStateException.class, () -> proxy.enviar(new SolicitudEvento()));
    }

    @Test
    void fallaAlConectarAUnPuertoSinServidor() throws IOException {
        ProxyCliente otro = new ProxyCliente(new BusEventosCliente());
        int puertoLibre;
        try (ServerSocket temporal = new ServerSocket(0)) {
            puertoLibre = temporal.getLocalPort();
        }

        assertThrows(IOException.class, () -> otro.conectar("localhost", puertoLibre));
        assertFalse(otro.estaConectado());
    }

    /** Devuelve null si no llega nada en 300 ms; la lectura pendiente termina al cerrar la conexión. */
    private static Evento recibirConEspera(ConexionEventos conexion) throws Exception {
        CompletableFuture<Evento> lectura = CompletableFuture.supplyAsync(() -> {
            try {
                return conexion.recibir();
            } catch (IOException e) {
                return null;
            }
        });
        try {
            return lectura.get(300, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            return null;
        }
    }
}
