package com.eq2.parchis.cliente.red;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.bus.ISubscriptor;
import com.eq2.parchis.comunes.eventos.ConectarEvento;
import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.EventoDeCliente;
import com.eq2.parchis.comunes.eventos.EventoDeServidor;
import com.eq2.parchis.comunes.eventos.FalloConexionEvento;
import com.eq2.parchis.comunes.red.ConexionEventos;
import com.eq2.parchis.comunes.red.ConfiguracionRed;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Conexión del cliente con el servidor. Los EventoDeCliente del bus se envían
 * por el socket y los EventoDeServidor que llegan se publican en el bus.
 */
public class ProxyCliente implements ISubscriptor {

    private final IBusEventos bus;
    private volatile ConexionEventos conexion;
    private String host;
    private int puerto;

    public ProxyCliente(IBusEventos bus) {
        this.bus = bus;
        bus.suscribir(EventoDeCliente.class, this);
    }

    public synchronized void conectar(String host, int puerto) throws IOException {
        if (estaConectado()) {
            throw new IllegalStateException("Ya existe una conexión con el servidor");
        }
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(host, puerto), ConfiguracionRed.TIEMPO_CONEXION_MS);
        } catch (IOException e) {
            socket.close();
            throw e;
        }
        ConexionEventos nueva = new ConexionEventos(socket);
        this.conexion = nueva;
        this.host = host;
        this.puerto = puerto;

        Thread lector = new Thread(() -> escuchar(nueva), "proxy-cliente-lector");
        lector.setDaemon(true);
        lector.start();
    }

    public synchronized void desconectar() {
        if (conexion != null) {
            conexion.close();
            conexion = null;
        }
    }

    public void enviar(Evento evento) {
        ConexionEventos actual = conexion;
        if (actual == null) {
            throw new IllegalStateException("No hay conexión con el servidor");
        }
        try {
            actual.enviar(evento);
        } catch (IOException e) {
            desconectar();
            throw new UncheckedIOException("No se pudo enviar " + evento, e);
        }
    }

    @Override
    public void manejar(Evento evento) {
        // La solicitud de entrar a la sala abre primero el socket.
        if (evento instanceof ConectarEvento conectar && !estaConectado()) {
            if (!conectarPara(conectar)) {
                return;
            }
        }
        try {
            enviar(evento);
        } catch (UncheckedIOException | IllegalStateException e) {
            notificarFallo("Se perdió la conexión con el servidor. Verifica que siga activo y vuelve a intentar.");
        }
    }

    private boolean conectarPara(ConectarEvento evento) {
        try {
            conectar(evento.getHost(), evento.getPuerto());
            return true;
        } catch (IOException e) {
            notificarFallo("No hay un servidor disponible en " + evento.getHost() + ":"
                    + evento.getPuerto() + ". Inicia el servidor y vuelve a intentar.");
            return false;
        }
    }

    private void notificarFallo(String mensaje) {
        publicar(new FalloConexionEvento(mensaje));
    }

    public void publicar(Evento evento) {
        bus.publicar(evento);
    }

    public boolean estaConectado() {
        ConexionEventos actual = conexion;
        return actual != null && actual.estaAbierta();
    }

    private void escuchar(ConexionEventos origen) {
        boolean conexionPerdida = false;
        try {
            while (true) {
                Evento evento = origen.recibir();
                if (evento instanceof EventoDeServidor) {
                    publicar(evento);
                }
            }
        } catch (IOException e) {
            // Si el proxy aún conserva esta conexión, el servidor la cerró inesperadamente.
            synchronized (this) {
                if (conexion == origen) {
                    conexion = null;
                    conexionPerdida = true;
                }
            }
        } finally {
            synchronized (this) {
                if (conexion == origen) {
                    conexion = null;
                }
            }
            origen.close();
        }
        if (conexionPerdida) {
            notificarFallo("Se perdió la conexión con el servidor. Verifica que siga activo y vuelve a intentar.");
        }
    }

    public String getHost() {
        return host;
    }

    public int getPuerto() {
        return puerto;
    }
}
