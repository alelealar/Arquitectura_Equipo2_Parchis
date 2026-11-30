package com.parchis.servidor.red;

import com.parchis.comunes.red.ClienteSocket;
import com.parchis.comunes.red.IReceptorMensajes;
import com.parchis.servidor.bus.BusEventosServidor;
import com.parchis.servidor.control.ControlPartidaServidor;
import com.parchis.servidor.dominio.ServidorJuego;
import java.io.IOException;
import java.net.*;
import java.util.ArrayList;

/** Acepta conexiones. Cada cliente tiene su propio bus y controlador. */
public class ServidorTCP implements AutoCloseable {
    private ServerSocket servidor;
    private ServidorJuego juego;
    private ArrayList<Sesion> sesiones;
    private volatile boolean cerrado;

    public ServidorTCP(String host, int puerto) throws IOException {
        servidor = new ServerSocket();
        servidor.setReuseAddress(true);
        servidor.bind(new InetSocketAddress(host, puerto));
        juego = new ServidorJuego(host + ":" + servidor.getLocalPort());
        sesiones = new ArrayList<>();
    }

    public int getPuerto() {
        return servidor.getLocalPort();
    }

    public ServidorJuego getJuego() {
        return juego;
    }

    public void atender() throws IOException {
        while (!cerrado) {
            try {
                Socket socket = servidor.accept();
                try {
                    Sesion sesion = new Sesion(socket);
                    synchronized (sesiones) {
                        if (cerrado) {
                            sesion.close();
                            return;
                        }
                        sesiones.add(sesion);
                    }
                    sesion.iniciar();
                } catch (IOException ex) {
                    socket.close();
                }
            } catch (SocketException ex) {
                if (!cerrado) {
                    throw ex;
                }
            }
        }
    }

    /** Reúne los objetos necesarios para atender a un cliente. */
    private class Sesion implements AutoCloseable, IReceptorMensajes {
        private BusEventosServidor bus;
        private ClienteSocket transporte;
        private ControlPartidaServidor control;
        private ProxyServidor proxy;
        private boolean terminada;

        public Sesion(Socket socket) throws IOException {
            transporte = new ClienteSocket(socket);
            bus = new BusEventosServidor();
            control = new ControlPartidaServidor(bus, juego);
            proxy = new ProxyServidor(bus, transporte);
            bus.suscribir(control);
            bus.suscribir(proxy);
        }

        public void iniciar() {
            transporte.iniciarRecepcion(this);
        }

        @Override
        public void recibirTramaTCP(String trama) {
            proxy.recibirTramaTCP(trama);
        }

        @Override
        public void conexionCerrada(String mensaje) {
            close();
        }

        @Override
        public synchronized void close() {
            if (!terminada) {
                terminada = true;
                transporte.close();
                bus.close();
                control.desconectar();
                synchronized (sesiones) {
                    sesiones.remove(this);
                }
            }
        }
    }

    @Override
    public void close() {
        cerrado = true;
        try {
            servidor.close();
        } catch (IOException ex) {
            System.err.println("No se pudo cerrar el servidor.");
        }
        ArrayList<Sesion> copia;
        synchronized (sesiones) {
            copia = new ArrayList<>(sesiones);
        }
        for (Sesion sesion : copia) {
            sesion.close();
        }
    }
}
