package com.eq2.parchis.cliente.red;

import com.eq2.parchis.cliente.bus.BusEventosCliente;
import com.eq2.parchis.comunes.dtos.SolicitudConexionDTO;
import com.eq2.parchis.comunes.eventos.ConectarEvento;
import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.red.ConexionEventos;
import org.junit.jupiter.api.Test;

import java.net.ServerSocket;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/** H3a: el ProxyCliente abre el socket al recibir ConectarEvento. */
class ProxyClienteConectarTest {

    @Test
    void conectarEventoAbreElSocketYLlegaSinHostNiPuerto() throws Exception {
        try (ServerSocket servidor = new ServerSocket(0)) {
            BusEventosCliente bus = new BusEventosCliente();
            ProxyCliente proxy = new ProxyCliente(bus);
            CompletableFuture<Evento> recibido = CompletableFuture.supplyAsync(() -> {
                try (ConexionEventos lado = new ConexionEventos(servidor.accept())) {
                    return lado.recibir();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });

            bus.publicar(new ConectarEvento(new SolicitudConexionDTO("Oliver"), "localhost", servidor.getLocalPort()));

            ConectarEvento enServidor = assertInstanceOf(ConectarEvento.class, recibido.get(3, TimeUnit.SECONDS));
            assertEquals("Oliver", enServidor.getDto().getNombre());
            assertNull(enServidor.getHost(), "host y puerto no viajan al servidor");
            proxy.desconectar();
        }
    }
}
