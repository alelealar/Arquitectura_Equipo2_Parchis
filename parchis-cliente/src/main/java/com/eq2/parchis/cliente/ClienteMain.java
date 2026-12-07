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

public class ClienteMain {

    public static void main(String[] args) {
        IBusEventos bus = new BusEventosCliente();
        IModeloCliente modelo = new ModeloCliente();

        IControlPartida controlPartida = new ControlPartida(modelo, bus);
        IControlConexion controlConexion = new ControlConexion(modelo, bus);
        IControlConfigurarUsuario controlConfiguracionUsuario = new ControlConfigurarUsuario(modelo, bus);

        new ManejadorEventosCliente(
                controlPartida,
                controlConexion,
                controlConfiguracionUsuario,
                bus
        );

        ProxyCliente proxy = new ProxyCliente(bus);
        Runtime.getRuntime().addShutdownHook(new Thread(proxy::desconectar));

        SwingUtilities.invokeLater(() -> {
            VistaSala vistaSala = new VistaSala(controlConexion, modelo, controlConfiguracionUsuario);
            NavegadorVistas navegador = new NavegadorVistas(modelo, controlPartida, vistaSala);
            navegador.setControlConexion(controlConexion);
            navegador.setControlConfigurarUsuario(controlConfiguracionUsuario);
            VentanaPrincipal ventanaPrincipal = new VentanaPrincipal(controlConexion, vistaSala);
            ventanaPrincipal.setVisible(true);
        });
    }
}