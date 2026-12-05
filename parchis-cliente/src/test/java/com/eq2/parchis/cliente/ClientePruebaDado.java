package com.eq2.parchis.cliente;

import com.eq2.parchis.cliente.bus.BusEventosCliente;
import com.eq2.parchis.cliente.control.ControlPartida;
import com.eq2.parchis.cliente.control.IControlPartida;
import com.eq2.parchis.cliente.eventos.ManejadorEventosCliente;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.ModeloCliente;
import com.eq2.parchis.cliente.red.ProxyCliente;
import com.eq2.parchis.cliente.vista.VistaPartida;
import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.red.ConfiguracionRed;

import javax.swing.*;
import java.io.IOException;

/**
 * Arranque de prueba del lanzamiento de dado con ids fijos (partida 1, jugadores 101 y 102),
 * sin pasar por la sala. Se usa con ServidorPruebaDado y se ejecuta desde IntelliJ;
 * no forma parte del jar.
 *
 * <p>Argumentos: [host] [puerto] [idJugadorLocal]</p>
 */
public class ClientePruebaDado {

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int puerto = args.length > 1 ? Integer.parseInt(args[1]) : ConfiguracionRed.PUERTO_POR_DEFECTO;

        // Identificadores fijos de la partida de prueba.
        Long idPartida = 1L;
        Long idJugadorLocal = args.length > 2 ? Long.parseLong(args[2]) : 101L;
        Long idJugadorActual = 101L;

        // 1. Crear el bus de eventos.
        IBusEventos bus = new BusEventosCliente();

        // 2. Crear el modelo.
        IModeloCliente modelo = new ModeloCliente(idPartida, idJugadorLocal, idJugadorActual);

        // 3. Crear el controlador.
        IControlPartida controlador = new ControlPartida(modelo, bus);

        // 4. Crear el manejador de eventos; se suscribe al bus al crearse.
        new ManejadorEventosCliente(controlador, bus);

        // 5. Crear el proxy.
        ProxyCliente proxy = new ProxyCliente(bus);

        // 6. Conectar con el servidor.
        try {
            proxy.conectar(host, puerto);
            System.out.println("Cliente conectado al servidor.");
            System.out.println("Jugador local: " + idJugadorLocal);

        } catch (IOException e) {
            System.err.println("No se pudo conectar con el servidor: " + e.getMessage());
            return;
        }

        // Cerrar la conexión al finalizar el cliente.
        Runtime.getRuntime().addShutdownHook(new Thread(proxy::desconectar));

        // 7. Crear y mostrar la pantalla de juego.
        SwingUtilities.invokeLater(() -> {
            VistaPartida vista = new VistaPartida(controlador, modelo);
            vista.setVisible(true);
        });
    }
}
