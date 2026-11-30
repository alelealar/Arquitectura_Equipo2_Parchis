package com.parchis.cliente.vista;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Selector sencillo con un botón para sumar y otro para restar. */
public class SelectorNumero extends JPanel {
    private int valor;
    private int minimo;
    private int maximo;
    private JButton btnSumar;
    private JButton btnRestar;
    private JLabel lblValor;

    public SelectorNumero(int valorInicial, int minimo, int maximo) {
        this.valor = valorInicial;
        this.minimo = minimo;
        this.maximo = maximo;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        btnSumar = crearBoton("+");
        btnRestar = crearBoton("−");
        lblValor = new JLabel(String.valueOf(valor), SwingConstants.CENTER);
        lblValor.setFont(new Font("Arial", Font.BOLD, 16));
        add(btnSumar, BorderLayout.WEST);
        add(lblValor, BorderLayout.CENTER);
        add(btnRestar, BorderLayout.EAST);

        btnSumar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (valor < maximo) {
                    setValor(valor + 1);
                }
            }
        });
        btnRestar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (valor > minimo) {
                    setValor(valor - 1);
                }
            }
        });
    }

    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Arial", Font.BOLD, 16));
        boton.setPreferredSize(new Dimension(26, 24));
        boton.setBorder(BorderFactory.createEmptyBorder());
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        return boton;
    }

    public int getValor() {
        return valor;
    }

    public void setValor(int valor) {
        if (valor >= minimo && valor <= maximo) {
            this.valor = valor;
            lblValor.setText(String.valueOf(valor));
        }
    }

    @Override
    public void setEnabled(boolean habilitado) {
        super.setEnabled(habilitado);
        if (btnSumar != null) {
            btnSumar.setEnabled(habilitado);
            btnRestar.setEnabled(habilitado);
        }
    }
}
