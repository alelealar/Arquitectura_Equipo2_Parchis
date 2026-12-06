package com.eq2.parchis.cliente.vista;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Fondo degradado que tenía la interfaz de la rama de configuración. */
public class PanelFondo extends JPanel {
    public PanelFondo() {
        setLayout(null);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D dibujo = (Graphics2D) g.create();
        dibujo.setPaint(new GradientPaint(0, 0, new Color(82, 255, 157),
                0, getHeight(), new Color(4, 41, 96)));
        dibujo.fillRect(0, 0, getWidth(), getHeight());
        dibujo.dispose();
    }
}
