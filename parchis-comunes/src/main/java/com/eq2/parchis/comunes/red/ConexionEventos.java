package com.eq2.parchis.comunes.red;

import com.eq2.parchis.comunes.eventos.Evento;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.Closeable;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Extremo de una conexión TCP que envía y recibe eventos serializados.
 * La usan ProxyCliente y ManejadorCliente para hablar el mismo protocolo.
 */
public class ConexionEventos implements Closeable {

    // Solo se aceptan clases del proyecto y de java.base al deserializar.
    private static final ObjectInputFilter FILTRO =
            ObjectInputFilter.Config.createFilter("com.eq2.parchis.**;java.base/*;!*");

    private final Socket socket;
    private final ObjectOutputStream salida;
    private final ObjectInputStream entrada;

    // Bloquea hasta recibir la cabecera de flujo del otro extremo.
    public ConexionEventos(Socket socket) throws IOException {
        this.socket = socket;
        try {
            this.salida = new ObjectOutputStream(new BufferedOutputStream(socket.getOutputStream()));
            // La cabecera debe salir antes de abrir la entrada, o ambos extremos se bloquean
            salida.flush();
            this.entrada = new ObjectInputStream(new BufferedInputStream(socket.getInputStream()));
            entrada.setObjectInputFilter(FILTRO);
        } catch (IOException e) {
            close();
            throw e;
        }
    }

    public synchronized void enviar(Evento evento) throws IOException {
        salida.writeObject(evento);
        // Evita que el flujo reutilice referencias de objetos ya enviados
        salida.reset();
        salida.flush();
    }

    // Bloquea hasta recibir un evento; lanza IOException al cerrarse la conexión.
    public Evento recibir() throws IOException {
        try {
            Object objeto = entrada.readObject();
            if (objeto instanceof Evento evento) {
                return evento;
            }
            throw new IOException("Se recibió un objeto que no es un evento: " + objeto);
        } catch (ClassNotFoundException e) {
            throw new IOException("Evento desconocido: " + e.getMessage(), e);
        }
    }

    public boolean estaAbierta() {
        return !socket.isClosed();
    }

    @Override
    public void close() {
        try {
            socket.close();
        } catch (IOException ignorada) {
            // El socket ya no se usa
        }
    }
}
