package com.parchis.comunes.red;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/** Envía y recibe texto. No decide las reglas de la partida. */
public class ClienteSocket implements AutoCloseable {
    private Socket socket;
    private BufferedReader entrada;
    private BufferedWriter salida;
    private volatile boolean cerrado;

    public ClienteSocket(Socket socket) throws IOException {
        this.socket = socket;
        this.entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        this.salida = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        this.cerrado = false;
    }

    public synchronized void enviarMensaje(String trama) {
        try {
            salida.write(trama);
            salida.newLine();
            salida.flush();
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudo enviar el mensaje.", ex);
        }
    }

    public void enviarRespuestaTCP(String trama) {
        enviarMensaje(trama);
    }

    public void iniciarRecepcion(final IReceptorMensajes receptor) {
        // Este hilo escucha la red para que la ventana siga respondiendo.
        Thread hilo = new Thread(new Runnable() {
            @Override
            public void run() {
                escuchar(receptor);
            }
        }, "escuchar-socket");
        hilo.setDaemon(true);
        hilo.start();
    }

    private void escuchar(IReceptorMensajes receptor) {
        String mensaje = "Se cerró la conexión. Abre de nuevo el cliente para reconectar.";
        try {
            String trama = leerTrama();
            while (trama != null && !cerrado) {
                receptor.recibirTramaTCP(trama);
                trama = leerTrama();
            }
        } catch (IOException | RuntimeException ex) {
            mensaje = "Se perdió la conexión. Abre de nuevo el cliente para reconectar.";
        } finally {
            if (!cerrado) {
                close();
                receptor.conexionCerrada(mensaje);
            }
        }
    }

    private String leerTrama() throws IOException {
        StringBuilder linea = new StringBuilder();
        int caracter;
        while ((caracter = entrada.read()) != -1) {
            if (caracter == '\n') {
                return linea.toString();
            }
            if (caracter != '\r') {
                linea.append((char) caracter);
            }
            if (linea.length() > 65536) {
                throw new IOException("Mensaje demasiado grande.");
            }
        }
        if (linea.length() > 0) {
            throw new IOException("Mensaje incompleto.");
        }
        return null;
    }

    @Override
    public synchronized void close() {
        if (!cerrado) {
            cerrado = true;
            try {
                socket.close();
            } catch (IOException ex) {
                System.err.println("No se pudo cerrar el socket.");
            }
        }
    }
}
