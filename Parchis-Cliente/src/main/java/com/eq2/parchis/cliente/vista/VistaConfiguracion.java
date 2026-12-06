package com.eq2.parchis.cliente.vista;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionListener;

/** Formulario visual de la rama anterior, conectado al controlador de sala actual. */
public class VistaConfiguracion extends PanelFondo {
    private final JTextField txtNombreSala = new JTextField();
    private final JTextField txtJugador = new JTextField();
    private final JTextField txtHost = new JTextField("localhost");
    private final JTextField txtPuerto = new JTextField("5050");
    private final SelectorNumero selectorFichas = new SelectorNumero(4, 1, 4);
    private final SelectorNumero selectorSeguras = new SelectorNumero(4, 1, 8);
    private final SelectorNumero selectorDado = new SelectorNumero(5, 1, 6);
    private final JLabel lblUsuario = Estilo.crearUsuario();
    private final JLabel lblMensaje = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnCrear = Estilo.crearBoton("Crear partida", Estilo.MORADO, 13);
    private final JButton btnCancelar = Estilo.crearBoton("Cancelar", Estilo.ROJO, 13);

    public VistaConfiguracion() {
        lblUsuario.setBounds(700, 26, 135, 25);
        add(lblUsuario);
        JLabel logo = Estilo.crearLogo(35);
        logo.setBounds(330, 27, 240, 49);
        add(logo);
        DibujoDado dado = new DibujoDado();
        dado.setBounds(494, 24, 20, 20);
        add(dado);

        JLabel titulo = new JLabel("Configurar Partida", SwingConstants.CENTER);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setBounds(290, 68, 320, 25);
        add(titulo);

        JPanel formulario = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g);
            }
        };
        formulario.setOpaque(false);
        formulario.setBackground(new Color(217, 217, 217));
        formulario.setBounds(270, 99, 360, 365);
        add(formulario);

        agregarEtiqueta(formulario, "Nombre de la sala:", 9);
        agregarCampo(formulario, txtNombreSala, 30, 300, 26);
        agregarEtiqueta(formulario, "Tu nombre:", 60);
        agregarCampo(formulario, txtJugador, 81, 300, 26);

        JLabel lblServidor = new JLabel("Servidor", SwingConstants.CENTER);
        lblServidor.setFont(new Font("Arial", Font.BOLD, 10));
        lblServidor.setBounds(10, 111, 340, 16);
        formulario.add(lblServidor);
        JLabel lblHost = new JLabel("Host");
        lblHost.setFont(new Font("Arial", Font.PLAIN, 10));
        lblHost.setBounds(30, 130, 42, 23);
        formulario.add(lblHost);
        txtHost.setFont(new Font("Arial", Font.PLAIN, 11));
        txtHost.setBounds(69, 130, 151, 25);
        formulario.add(txtHost);
        JLabel lblPuerto = new JLabel("Puerto");
        lblPuerto.setFont(new Font("Arial", Font.PLAIN, 10));
        lblPuerto.setBounds(228, 130, 42, 23);
        formulario.add(lblPuerto);
        txtPuerto.setFont(new Font("Arial", Font.PLAIN, 11));
        txtPuerto.setBounds(270, 130, 60, 25);
        formulario.add(txtPuerto);

        agregarEtiqueta(formulario, "Número de fichas por jugador:", 160);
        selectorFichas.setBounds(137, 180, 86, 26);
        formulario.add(selectorFichas);
        agregarEtiqueta(formulario, "Casillas seguras por ala:", 209);
        selectorSeguras.setBounds(137, 229, 86, 26);
        formulario.add(selectorSeguras);
        agregarEtiqueta(formulario, "Valor del dado para salir de la base:", 258);
        selectorDado.setBounds(137, 278, 86, 26);
        formulario.add(selectorDado);

        btnCrear.setBounds(39, 321, 128, 29);
        formulario.add(btnCrear);
        btnCancelar.setBounds(193, 321, 128, 29);
        formulario.add(btnCancelar);

        lblMensaje.setForeground(new Color(255, 235, 180));
        lblMensaje.setFont(new Font("Arial", Font.BOLD, 12));
        lblMensaje.setBounds(220, 470, 460, 24);
        add(lblMensaje);
    }

    private void agregarEtiqueta(JPanel panel, String texto, int y) {
        JLabel etiqueta = new JLabel(texto, SwingConstants.CENTER);
        etiqueta.setFont(new Font("Arial", Font.BOLD, 10));
        etiqueta.setForeground(Color.BLACK);
        etiqueta.setBounds(10, y, 340, 19);
        panel.add(etiqueta);
    }

    private void agregarCampo(JPanel panel, JTextField campo, int y, int ancho, int alto) {
        campo.setFont(new Font("Arial", Font.PLAIN, 11));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)));
        campo.setBounds(30, y, ancho, alto);
        panel.add(campo);
    }

    public void addCrearListener(ActionListener listener) { btnCrear.addActionListener(listener); }
    public void addCancelarListener(ActionListener listener) { btnCancelar.addActionListener(listener); }
    public String getNombreSala() { return txtNombreSala.getText(); }
    public String getNombreJugador() { return txtJugador.getText(); }
    public String getHost() { return txtHost.getText(); }
    public String getPuerto() { return txtPuerto.getText(); }
    public int getCantidadFichas() { return selectorFichas.getValor(); }
    public int getCasillasSeguras() { return selectorSeguras.getValor(); }
    public int getDadoSalida() { return selectorDado.getValor(); }

    public void setUsuario(String usuario) {
        lblUsuario.setText(usuario);
        txtJugador.setText(usuario);
    }

    public void mostrarError(String mensaje) { lblMensaje.setText(mensaje); }

    public void limpiar() {
        txtNombreSala.setText("");
        selectorFichas.setValor(4);
        selectorSeguras.setValor(4);
        selectorDado.setValor(5);
        lblMensaje.setText(" ");
    }
}
