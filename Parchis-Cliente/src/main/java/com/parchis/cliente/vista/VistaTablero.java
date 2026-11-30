package com.parchis.cliente.vista;

import com.parchis.cliente.control.ControlConfiguracion;
import com.parchis.cliente.modelo.IModeloCliente;
import com.parchis.cliente.modelo.IObservador;
import com.parchis.comunes.dto.ConfiguracionDTO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Sala en espera con el tablero visual del proyecto de Eq2. */
public class VistaTablero extends PanelFondo implements IObservador {
    private ControlConfiguracion control;
    private IModeloCliente modelo;
    private JTextArea txtDatos;
    private JLabel lblTitulo;
    private JLabel lblMensaje;
    private JButton btnBorrar;
    private JPanel datosSala;
    private DibujoTablero tablero;

    public VistaTablero(ControlConfiguracion control, IModeloCliente modelo) {
        this.control = control;
        this.modelo = modelo;
        inicializarComponentes();
        modelo.agregarObservador(this);
    }

    private void inicializarComponentes() {
        lblTitulo = new JLabel("Sala en espera");
        lblTitulo.setForeground(Color.WHITE);
        add(lblTitulo);

        datosSala = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, 65));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
        };
        datosSala.setOpaque(false);
        txtDatos = new JTextArea();
        txtDatos.setEditable(false);
        txtDatos.setOpaque(false);
        txtDatos.setForeground(Color.WHITE);
        txtDatos.setLineWrap(true);
        txtDatos.setWrapStyleWord(true);
        datosSala.add(txtDatos);
        add(datosSala);

        btnBorrar = Estilo.crearBoton("Borrar partida y configurar otra", Estilo.ROJO, 13);
        btnBorrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                solicitarBorrarPartida();
            }
        });
        add(btnBorrar);
        lblMensaje = new JLabel("");
        lblMensaje.setForeground(Color.WHITE);
        add(lblMensaje);

        // Se agrega al final para que el dibujo quede detrás de los controles.
        tablero = new DibujoTablero();
        add(tablero);
    }

    @Override
    public void doLayout() {
        // Las posiciones son las del diseño de Eq2 (1220 x 750).
        double escalaX = getWidth() / 1220.0;
        double escalaY = getHeight() / 750.0;
        tablero.setBounds(0, 0, getWidth(), getHeight());
        ubicar(lblTitulo, 22, 26, 235, 40, escalaX, escalaY);
        ubicar(datosSala, 22, 253, 235, 238, escalaX, escalaY);
        txtDatos.setBounds(12, 12, datosSala.getWidth() - 24, datosSala.getHeight() - 24);
        ubicar(btnBorrar, 961, 670, 245, 42, escalaX, escalaY);
        ubicar(lblMensaje, 22, 718, 235, 24, escalaX, escalaY);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, (int) (23 * escalaX)));
        txtDatos.setFont(new Font("Arial", Font.PLAIN, Math.max(10, (int) (13 * escalaX))));
        btnBorrar.setFont(new Font("Arial", Font.BOLD, Math.max(10, (int) (13 * escalaX))));
        lblMensaje.setFont(new Font("Arial", Font.PLAIN, Math.max(10, (int) (12 * escalaX))));
    }

    private void ubicar(JComponent componente, int x, int y, int ancho, int alto, double escalaX, double escalaY) {
        componente.setBounds((int) (x * escalaX), (int) (y * escalaY),
                (int) (ancho * escalaX), (int) (alto * escalaY));
    }

    public void solicitarBorrarPartida() {
        control.eliminarPartidaConfigurada(modelo.getIdPartida());
    }

    public void mostrarTableroYDatosPartida(ConfiguracionDTO config, String idPartida, String infoConexion) {
        txtDatos.setText("Sala: " + config.getNombreSala()
                + "\n\nID de partida:\n" + idPartida
                + "\n\nConexión: " + infoConexion
                + "\n\nFichas por jugador: " + config.getCantidadFichas()
                + "\nSeguras por ala: " + config.getCasillasSeguras()
                + "\nDado de salida: " + config.getNumDadoSalida());
        tablero.setConfiguracion(config);
    }

    public void setUsuario(String usuario) {
        tablero.setUsuario(usuario);
    }

    @Override
    public void actualizar() {
        if (modelo.getConfig() != null) {
            mostrarTableroYDatosPartida(modelo.getConfig(), modelo.getIdPartida(), modelo.getInfoConexion());
        }
        btnBorrar.setEnabled(!modelo.isPendiente());
        if (modelo.isPendiente()) {
            lblMensaje.setText("Borrando sala…");
        } else {
            lblMensaje.setText(modelo.getMensaje());
        }
    }
}
