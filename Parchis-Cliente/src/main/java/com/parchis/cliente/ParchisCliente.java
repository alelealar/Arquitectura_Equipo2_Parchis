package com.parchis.cliente;

import com.parchis.cliente.control.ControlConfiguracion;
import com.parchis.cliente.modelo.ModeloCliente;
import com.parchis.cliente.red.ConexionCliente;
import com.parchis.cliente.vista.VentanaPrincipal;
import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class ParchisCliente {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int puerto = 5000;
        try {
            if (args.length > 0) {
                host = args[0];
            }
            if (args.length > 1) {
                puerto = Integer.parseInt(args[1]);
            }
            // Metal permite pintar los botones con los colores de las referencias.
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            final ModeloCliente modelo = new ModeloCliente();
            final ConexionCliente conexion = new ConexionCliente(host, puerto, modelo);
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    ControlConfiguracion control = new ControlConfiguracion(modelo, conexion.getBus());
                    VentanaPrincipal ventana = new VentanaPrincipal(control, modelo);
                    ventana.addWindowListener(new WindowAdapter() {
                        @Override
                        public void windowClosed(WindowEvent e) {
                            conexion.close();
                        }
                    });
                    ventana.setVisible(true);
                }
            });
        } catch (Exception ex) {
            System.err.println("No se pudo conectar: " + ex.getMessage());
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    JOptionPane.showMessageDialog(null,
                            "No se pudo conectar. Inicia primero el servidor y vuelve a abrir el cliente.",
                            "Conexión Parchís", JOptionPane.ERROR_MESSAGE);
                }
            });
        }
    }
}
