package com.eq2.parchis.cliente.vista;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Graphics;

/** Dado decorativo usado por las pantallas antiguas. */
public class DibujoDado extends JComponent {
    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(Color.WHITE);
        g.fillRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 5, 5);
        g.setColor(new Color(30, 30, 30));
        int punto = Math.max(2, getWidth() / 7);
        int izquierda = getWidth() / 4;
        int derecha = getWidth() * 3 / 4 - punto;
        int arriba = getHeight() / 4;
        int abajo = getHeight() * 3 / 4 - punto;
        g.fillOval(izquierda, arriba, punto, punto);
        g.fillOval(derecha, arriba, punto, punto);
        g.fillOval(getWidth() / 2 - punto / 2, getHeight() / 2 - punto / 2, punto, punto);
        g.fillOval(izquierda, abajo, punto, punto);
        g.fillOval(derecha, abajo, punto, punto);
    }
}
