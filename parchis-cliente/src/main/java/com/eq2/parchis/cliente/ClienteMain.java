package com.eq2.parchis.cliente;

import com.eq2.parchis.cliente.bus.BusEventosCliente;
import com.eq2.parchis.cliente.control.*;
import com.eq2.parchis.cliente.eventos.ManejadorEventosCliente;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.ModeloCliente;
import com.eq2.parchis.cliente.red.ProxyCliente;
import com.eq2.parchis.cliente.vista.VistaSala;
import com.eq2.parchis.cliente.vista.NavegadorVistas;
import com.eq2.parchis.cliente.vista.VentanaPrincipal;
import com.eq2.parchis.comunes.bus.IBusEventos;

import javax.swing.*;

/**
 * Punto de entrada de ParchisCliente.jar.
 * Ensambla los componentes del cliente y abre la sala.
 */
public class ClienteMain {

    // Ensambla el cliente: todo pasa por el bus y el socket se abre al conectar desde la sala.
    public static void main(String[] args) {
        // 1. Crear el bus de eventos.
        IBusEventos bus = new BusEventosCliente();

        // 2. Crear el modelo; la partida y el jugador se conocen al entrar a la sala.
        IModeloCliente modelo = new ModeloCliente();

        // 3. Crear los controladores.
        IControlPartida controlPartida = new ControlPartida(modelo, bus);
        IControlConexion controlConexion = new ControlConexion(modelo, bus);
        IControlConfigurarUsuario controlConfiguracionUsuario = new ControlConfigurarUsuario(modelo, bus);

        // 4. Crear el manejador de eventos.
        new ManejadorEventosCliente(
                controlPartida,
                controlConexion,
                controlConfiguracionUsuario,
                bus
        );

        // 5. Crear el proxy; abre el socket cuando la sala pide conectar.
        ProxyCliente proxy = new ProxyCliente(bus);
        Runtime.getRuntime().addShutdownHook(new Thread(proxy::desconectar));

        // 6. Mostrar la sala; al iniciar la partida el navegador abre la pantalla de juego.
        SwingUtilities.invokeLater(() -> {
            VistaSala vistaSala = new VistaSala(controlConexion, modelo, controlConfiguracionUsuario);
            new NavegadorVistas(modelo, controlPartida, vistaSala);
            VentanaPrincipal ventanaPrincipal = new VentanaPrincipal(controlConexion, vistaSala);
            ventanaPrincipal.setVisible(true);
        });
    }
}
