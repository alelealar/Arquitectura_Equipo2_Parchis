package com.eq2.parchis.cliente.vista;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Graphics;

/** Icono decorativo de la comunidad de jugadores. */
public class DibujoComunidad extends JComponent {
    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Color.WHITE);
        g.fillOval(0, 0, 41, 41);
        g.setColor(new Color(15, 75, 111));
        g.fillRoundRect(8, 12, 25, 18, 10, 10);
        g.fillRect(12, 10, 5, 5);
        g.fillRect(24, 10, 5, 5);
        g.setColor(Color.WHITE);
        g.fillOval(14, 18, 4, 5);
        g.fillOval(24, 18, 4, 5);
        g.drawArc(16, 20, 10, 7, 200, 140);
    }
}
