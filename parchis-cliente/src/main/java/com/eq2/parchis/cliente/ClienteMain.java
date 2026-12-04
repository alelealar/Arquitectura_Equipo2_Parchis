package com.eq2.parchis.cliente;

import com.eq2.parchis.cliente.bus.BusEventosCliente;
import com.eq2.parchis.cliente.control.ControlPartida;
import com.eq2.parchis.cliente.control.IControlPartida;
import com.eq2.parchis.cliente.control.ControlConexion;
import com.eq2.parchis.cliente.control.IControlConexion;
import com.eq2.parchis.cliente.eventos.ManejadorEventosCliente;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.ModeloCliente;
import com.eq2.parchis.cliente.red.ProxyCliente;
import com.eq2.parchis.cliente.vista.VistaPruebaH5;
import com.eq2.parchis.cliente.vista.VistaSala;
import com.eq2.parchis.cliente.vista.NavegadorVistas;
import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.red.ConfiguracionRed;

import javax.swing.*;
import java.io.IOException;
import java.util.Arrays;

/**
 * Punto de entrada de ParchisCliente.jar.
 *
 * <p>ESQUELETO: aquí se armará el ensamblado del cliente:
 * BusEventosCliente, ProxyCliente, ManejadorEventosCliente,
 * ControladorCliente, ModeloCliente y la primera pantalla.</p>
 */
public class ClienteMain {

    // H3: bandera para arrancar la prueba del H5 con ids fijos.
    private static final String BANDERA_PRUEBA_H5 = "--prueba-h5";

//    public static void main(String[] args) {
//        System.out.println("Cliente Parchis - se conectará por defecto al puerto "
//                + ConfiguracionRed.PUERTO_POR_DEFECTO);
//         TODO: mostrar pantalla inicial (crear partida / unirse a partida)
//    }

    // H3: por defecto el cliente entra por la sala; --prueba-h5 conserva la prueba del H5.
    public static void main(String[] args) {
        if (Arrays.asList(args).contains(BANDERA_PRUEBA_H5)) {
            iniciarPruebaH5(Arrays.stream(args).filter(a -> !a.equals(BANDERA_PRUEBA_H5)).toArray(String[]::new));
            return;
        }
        iniciarSala();
    }

    /**
     * Prueba del H5 con ids fijos.
     * Uso: --prueba-h5 [host] [puerto] [idJugadorLocal]
     */
    private static void iniciarPruebaH5(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int puerto = args.length > 1 ? Integer.parseInt(args[1]) : ConfiguracionRed.PUERTO_POR_DEFECTO;

        // Identificadores provisionales para H5.
        Long idPartida = 1L;
        Long idJugadorLocal = args.length > 2 ? Long.parseLong(args[2]) : 101L;
        Long idJugadorActual = 101L;

        // 1. Crear el bus de eventos.
        IBusEventos bus = new BusEventosCliente();

        // 2. Crear el modelo.
        IModeloCliente modelo = new ModeloCliente(idPartida, idJugadorLocal, idJugadorActual);

        // 3. Crear el controlador.
        IControlPartida controlador = new ControlPartida(modelo, bus);

        // 4. Crear el manejador de eventos.
        ManejadorEventosCliente manejador = new ManejadorEventosCliente(controlador, bus);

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

        // 7. Crear y mostrar la vista de prueba.
        SwingUtilities.invokeLater(() -> {
            VistaPruebaH5 vista = new VistaPruebaH5(controlador, modelo);
            vista.setVisible(true);
        });
    }

    // H3: ensambla el cliente; todo pasa por el bus y el socket se abre al conectar desde la sala.
    private static void iniciarSala() {
        IBusEventos bus = new BusEventosCliente();
        IModeloCliente modelo = new ModeloCliente();
        IControlPartida controlPartida = new ControlPartida(modelo, bus);
        IControlConexion controlConexion = new ControlConexion(modelo, bus);
        new ManejadorEventosCliente(controlPartida, controlConexion, bus);
        ProxyCliente proxy = new ProxyCliente(bus);
        Runtime.getRuntime().addShutdownHook(new Thread(proxy::desconectar));

        SwingUtilities.invokeLater(() -> {
            VistaSala vistaSala = new VistaSala(controlConexion, modelo);
            new NavegadorVistas(modelo, controlPartida, vistaSala);
            vistaSala.setVisible(true);
        });
    }
}
