package com.eq2.parchis.servidor.red;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.bus.ISubscriptor;
import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.EventoDeServidor;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Acepta conexiones de jugadores y traduce entre el socket y el bus del servidor.
 * Lo que llega de un cliente se publica en el bus, los EventoDeServidor del bus
 * se envían al destino indicado o a todos.
 */
public class ProxyServidor implements ISubscriptor {

    private final int puerto;
    private final IBusEventos bus;
    private final Map<Long, ManejadorCliente> conexiones = new ConcurrentHashMap<>();
    private final AtomicLong siguienteId = new AtomicLong(1);
    private volatile ServerSocket serverSocket;

    // Con puerto 0 el sistema asigna uno libre.
    public ProxyServidor(int puerto, IBusEventos bus) {
        this.puerto = puerto;
        this.bus = bus;
        bus.suscribir(EventoDeServidor.class, this);
    }

    // Abre el puerto y acepta conexiones en un hilo propio.
    public void iniciar() throws IOException {
        if (serverSocket != null) {
            throw new IllegalStateException("El servidor ya está iniciado");
        }
        serverSocket = new ServerSocket(puerto);
        new Thread(this::aceptarConexiones, "proxy-servidor-aceptar").start();
    }

    private void aceptarConexiones() {
        while (!serverSocket.isClosed()) {
            try {
                Socket socket = serverSocket.accept();
                new ManejadorCliente(siguienteId.getAndIncrement(), socket, this).iniciar();
            } catch (IOException e) {
                if (!serverSocket.isClosed()) {
                    System.err.println("ProxyServidor: error al aceptar conexión: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public void manejar(Evento evento) {
        if (evento.esParaTodos()) {
            conexiones.values().forEach(c -> c.enviar(evento));
            return;
        }
        ManejadorCliente destino = conexiones.get(evento.getIdConexionDestino());
        if (destino != null) {
            destino.enviar(evento);
        } else {
            System.err.println("ProxyServidor: no existe la conexión destino de " + evento);
        }
    }

    public void publicar(Evento evento) {
        bus.publicar(evento);
    }

    void registrar(ManejadorCliente manejador) {
        conexiones.put(manejador.getIdConexion(), manejador);
        System.out.println("Conexión " + manejador.getIdConexion() + " abierta");
    }

    void conexionCerrada(long idConexion) {
        if (conexiones.remove(idConexion) != null) {
            System.out.println("Conexión " + idConexion + " cerrada");
            ConexionCerradaEvento evento = new ConexionCerradaEvento();
            evento.setIdConexionOrigen(idConexion);
            publicar(evento);
        }
    }

    // Cierra el puerto y todas las conexiones abiertas.
    public void detener() {
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException ignorada) {
            // Se está cerrando el servidor
        }
        conexiones.values().forEach(ManejadorCliente::cerrar);
    }

    // Puerto real en el que escucha; distinto del pedido si se usó 0.
    public int getPuerto() {
        return serverSocket != null ? serverSocket.getLocalPort() : puerto;
    }

    public int getNumeroConexiones() {
        return conexiones.size();
    }
}
