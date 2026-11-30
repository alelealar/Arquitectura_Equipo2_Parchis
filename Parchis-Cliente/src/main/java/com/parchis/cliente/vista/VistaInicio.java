package com.parchis.cliente.vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VistaInicio extends PanelFondo {
    private VentanaPrincipal ventana;
    private JLabel lblUsuario;

    public VistaInicio(VentanaPrincipal ventana) {
        this.ventana = ventana;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        lblUsuario = Estilo.crearUsuario();
        lblUsuario.setBounds(700, 25, 130, 25);
        add(lblUsuario);
        JButton btnUsuario = new JButton("✎");
        btnUsuario.setBounds(835, 25, 30, 27);
        btnUsuario.setFont(new Font("Dialog", Font.PLAIN, 20));
        btnUsuario.setMargin(new Insets(0, 0, 0, 0));
        btnUsuario.setBorderPainted(false);
        btnUsuario.setContentAreaFilled(false);
        btnUsuario.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String nombre = JOptionPane.showInputDialog(VistaInicio.this, "Nombre de usuario:", lblUsuario.getText());
                if (nombre != null && !nombre.trim().isEmpty()) {
                    ventana.cambiarUsuario(nombre.trim());
                }
            }
        });
        add(btnUsuario);

        JLabel logo = Estilo.crearLogo(70);
        logo.setBounds(240, 74, 420, 110);
        add(logo);
        DibujoDado dado = new DibujoDado();
        dado.setBounds(553, 71, 24, 24);
        add(dado);

        JButton btnCrear = Estilo.crearBoton("Crear Partida", Estilo.MORADO, 21);
        btnCrear.setBounds(228, 255, 198, 63);
        btnCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clickCrearPartida();
            }
        });
        add(btnCrear);
        JButton btnUnirse = Estilo.crearBoton("Unirse a Partida", Estilo.MORADO, 21);
        btnUnirse.setBounds(474, 255, 198, 63);
        btnUnirse.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JOptionPane.showMessageDialog(VistaInicio.this,
                        "Esta opción todavía no está disponible.", "Unirse a partida", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        add(btnUnirse);

        DibujoComunidad comunidad = new DibujoComunidad();
        comunidad.setBounds(429, 402, 42, 42);
        add(comunidad);
        JLabel texto = new JLabel("Únete a nuestra comunidad", SwingConstants.CENTER);
        texto.setForeground(Color.WHITE);
        texto.setFont(new Font("Arial", Font.BOLD, 11));
        texto.setBounds(300, 450, 300, 20);
        add(texto);
    }

    public void clickCrearPartida() {
        ventana.mostrarConfiguracion();
    }

    public void setUsuario(String usuario) {
        lblUsuario.setText(usuario);
    }
}
