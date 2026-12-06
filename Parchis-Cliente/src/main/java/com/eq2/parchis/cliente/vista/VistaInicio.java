package com.eq2.parchis.cliente.vista;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import java.awt.Font;
import java.awt.Insets;

/** Pantalla inicial recuperada de la rama de configuración. */
public class VistaInicio extends PanelFondo {
    private final VentanaPrincipal ventana;
    private final JLabel lblUsuario;

    public VistaInicio(VentanaPrincipal ventana) {
        this.ventana = ventana;
        lblUsuario = Estilo.crearUsuario();
        lblUsuario.setBounds(700, 25, 130, 25);
        add(lblUsuario);

        JButton btnUsuario = new JButton("✎");
        btnUsuario.setBounds(835, 25, 30, 27);
        btnUsuario.setFont(new Font("Dialog", Font.PLAIN, 20));
        btnUsuario.setMargin(new Insets(0, 0, 0, 0));
        btnUsuario.setBorderPainted(false);
        btnUsuario.setContentAreaFilled(false);
        btnUsuario.addActionListener(e -> cambiarUsuario());
        add(btnUsuario);

        JLabel logo = Estilo.crearLogo(70);
        logo.setBounds(240, 74, 420, 110);
        add(logo);
        DibujoDado dado = new DibujoDado();
        dado.setBounds(553, 71, 24, 24);
        add(dado);

        JButton btnCrear = Estilo.crearBoton("Crear Partida", Estilo.MORADO, 21);
        btnCrear.setBounds(228, 255, 198, 63);
        btnCrear.addActionListener(e -> ventana.mostrarConfiguracion());
        add(btnCrear);

        JButton btnUnirse = Estilo.crearBoton("Unirse a Partida", Estilo.MORADO, 21);
        btnUnirse.setBounds(474, 255, 198, 63);
        btnUnirse.addActionListener(e -> ventana.unirse());
        add(btnUnirse);

        DibujoComunidad comunidad = new DibujoComunidad();
        comunidad.setBounds(429, 402, 42, 42);
        add(comunidad);
        JLabel texto = new JLabel("Únete a nuestra comunidad", SwingConstants.CENTER);
        texto.setForeground(java.awt.Color.WHITE);
        texto.setFont(new Font("Arial", Font.BOLD, 11));
        texto.setBounds(300, 450, 300, 20);
        add(texto);
    }

    private void cambiarUsuario() {
        String nuevo = JOptionPane.showInputDialog(this, "Nombre de usuario:", lblUsuario.getText());
        if (nuevo != null && !nuevo.trim().isEmpty()) {
            ventana.cambiarUsuario(nuevo.trim());
        }
    }

    public String getUsuario() { return lblUsuario.getText(); }

    public void setUsuario(String usuario) { lblUsuario.setText(usuario); }
}
