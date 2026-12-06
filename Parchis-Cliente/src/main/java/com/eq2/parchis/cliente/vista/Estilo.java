package com.eq2.parchis.cliente.vista;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;

/** Estilos compartidos por las pantallas de inicio y configuración. */
public final class Estilo {
    public static final Color MORADO = new Color(91, 0, 171);
    public static final Color ROJO = new Color(199, 13, 35);

    private Estilo() { }

    public static JButton crearBoton(String texto, Color color, int tamanoLetra) {
        JButton boton = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                super.paintComponent(g);
            }
        };
        boton.setBackground(color);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Arial", Font.BOLD, tamanoLetra));
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setBorder(new EmptyBorder(5, 8, 5, 8));
        boton.setFocusPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    public static JLabel crearLogo(int tamanoLetra) {
        JLabel logo = new JLabel("PARCHIS", SwingConstants.CENTER);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial Black", Font.BOLD, tamanoLetra));
        return logo;
    }

    public static JLabel crearUsuario() {
        JLabel usuario = new JLabel("UsuarioA", SwingConstants.RIGHT);
        usuario.setForeground(Color.WHITE);
        usuario.setFont(new Font("Arial", Font.BOLD, 14));
        return usuario;
    }
}
