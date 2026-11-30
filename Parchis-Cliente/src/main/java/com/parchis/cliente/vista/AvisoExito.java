package com.parchis.cliente.vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;

/** Aviso que se muestra encima del formulario hasta presionar OK. */
public class AvisoExito extends JPanel {
    private JButton btnOK;

    public AvisoExito() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        // La capa recibe los clics para no pulsar el formulario que queda debajo.
        addMouseListener(new MouseAdapter() { });
        JPanel aviso = new JPanel(null);
        aviso.setBackground(Color.WHITE);
        aviso.setPreferredSize(new Dimension(444, 162));
        JLabel mensaje = new JLabel("¡Partida configurada con éxito!", SwingConstants.CENTER);
        mensaje.setFont(new Font("Arial", Font.PLAIN, 23));
        mensaje.setForeground(Color.BLACK);
        mensaje.setBounds(12, 30, 420, 40);
        aviso.add(mensaje);
        btnOK = Estilo.crearBoton("OK", Estilo.MORADO, 13);
        btnOK.setBounds(163, 87, 118, 40);
        aviso.add(btnOK);
        GridBagConstraints posicion = new GridBagConstraints();
        posicion.insets = new Insets(40, 0, 0, 0);
        add(aviso, posicion);
    }

    public void addOKListener(ActionListener escuchador) {
        btnOK.addActionListener(escuchador);
    }

    public void enfocarBoton() {
        btnOK.requestFocusInWindow();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int x = (getWidth() - 444) / 2;
        int y = (getHeight() - 162) / 2 + 20;
        g.setColor(new Color(0, 0, 0, 65));
        g.fillRect(x + 23, y + 23, 444, 162);
    }
}
