package com.eq2.parchis.servidor.red;

import com.eq2.parchis.comunes.eventos.Evento;
import com.eq2.parchis.comunes.eventos.EventoDeCliente;
import com.eq2.parchis.comunes.red.ConexionEventos;

import java.io.IOException;
import java.net.Socket;

/**
 * Atiende la conexión de un jugador en su propio hilo: lee sus eventos y los
 * entrega al ProxyServidor marcados con el id de la conexión.
 */
class ManejadorCliente implements Runnable {

    private final long idConexion;
    private final Socket socket;
    private final ProxyServidor proxy;
    private volatile ConexionEventos conexion;

    ManejadorCliente(long idConexion, Socket socket, ProxyServidor proxy) {
        this.idConexion = idConexion;
        this.socket = socket;
        this.proxy = proxy;
    }

    void iniciar() {
        Thread hilo = new Thread(this, "conexion-" + idConexion);
        hilo.setDaemon(true);
        hilo.start();
    }

    @Override
    public void run() {
        try {
            conexion = new ConexionEventos(socket);
            proxy.registrar(this);
            while (true) {
                Evento evento = conexion.recibir();
                if (evento instanceof EventoDeCliente) {
                    // El origen lo fija el servidor, no el cliente
                    evento.setIdConexionOrigen(idConexion);
                    evento.setIdConexionDestino(null);
                    proxy.publicar(evento);
                } else {
                    System.err.println("ProxyServidor: se ignora evento no permitido de la conexión "
                            + idConexion + ": " + evento);
                }
            }
        } catch (IOException e) {
            // El cliente cerró la conexión o se perdió la red
        } finally {
            cerrar();
            proxy.conexionCerrada(idConexion);
        }
    }

    void enviar(Evento evento) {
        try {
            conexion.enviar(evento);
        } catch (IOException e) {
            // El hilo lector detecta el cierre y avisa al proxy
            cerrar();
        }
    }

    void cerrar() {
        if (conexion != null) {
            conexion.close();
        } else {
            try {
                socket.close();
            } catch (IOException ignorada) {
                // El socket ya no se usa
            }
        }
    }

    long getIdConexion() {
        return idConexion;
    }
}
