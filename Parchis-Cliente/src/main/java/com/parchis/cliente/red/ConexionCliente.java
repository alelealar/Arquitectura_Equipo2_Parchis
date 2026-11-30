package com.parchis.cliente.red;

import com.parchis.cliente.bus.BusEventosCliente;
import com.parchis.cliente.control.ManejadorEventosCliente;
import com.parchis.cliente.modelo.IModeloCliente;
import com.parchis.comunes.eventos.ErrorConfiguracionEvent;
import com.parchis.comunes.red.ClienteSocket;
import com.parchis.comunes.red.IReceptorMensajes;
import java.io.IOException;
import java.net.Socket;
import java.net.InetSocketAddress;

/** Crea y conecta los objetos del cliente. */
public class ConexionCliente implements AutoCloseable, IReceptorMensajes {
    private BusEventosCliente bus;
    private ClienteSocket socket;
    private ProxyCliente proxy;

    public ConexionCliente(String host, int puerto, IModeloCliente modelo) throws IOException {
        Socket conexion = new Socket();
        try {
            conexion.connect(new InetSocketAddress(host, puerto), 3000);
            socket = new ClienteSocket(conexion);
        } catch (IOException | RuntimeException ex) {
            conexion.close();
            throw ex;
        }
        bus = new BusEventosCliente();
        proxy = new ProxyCliente(bus, socket);
        bus.suscribir(proxy);
        bus.suscribir(new ManejadorEventosCliente(modelo));
        socket.iniciarRecepcion(this);
    }

    @Override
    public void recibirTramaTCP(String trama) {
        proxy.recibirTramaTCP(trama);
    }

    @Override
    public void conexionCerrada(String mensaje) {
        bus.publicar(new ErrorConfiguracionEvent(mensaje));
    }

    public BusEventosCliente getBus() {
        return bus;
    }

    @Override
    public void close() {
        socket.close();
        bus.close();
    }
}
