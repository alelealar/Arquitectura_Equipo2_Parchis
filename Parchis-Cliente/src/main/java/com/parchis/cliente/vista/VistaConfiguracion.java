package com.parchis.cliente.vista;

import com.parchis.cliente.control.ControlConfiguracion;
import com.parchis.cliente.modelo.IModeloCliente;
import com.parchis.cliente.modelo.IObservador;
import com.parchis.comunes.dto.ConfiguracionDTO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VistaConfiguracion extends PanelFondo implements IObservador {
    private ControlConfiguracion control;
    private IModeloCliente modelo;
    private JTextField txtNombreSala;
    private SelectorNumero selectorFichas;
    private SelectorNumero selectorSeguras;
    private SelectorNumero selectorDado;
    private JButton btnCrear;
    private JButton btnCancelar;
    private JLabel lblUsuario;
    private JTextArea lblMensaje;
    private String idAnterior;

    public VistaConfiguracion(ControlConfiguracion control, IModeloCliente modelo) {
        this.control = control;
        this.modelo = modelo;
        inicializarComponentes();
        modelo.agregarObservador(this);
    }

    private void inicializarComponentes() {
        lblUsuario = Estilo.crearUsuario();
        lblUsuario.setBounds(700, 26, 135, 25);
        add(lblUsuario);
        JLabel logo = Estilo.crearLogo(35);
        logo.setBounds(330, 34, 240, 49);
        add(logo);
        DibujoDado dado = new DibujoDado();
        dado.setBounds(494, 30, 10, 10);
        add(dado);
        JLabel titulo = new JLabel("Configurar Partida", SwingConstants.CENTER);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setBounds(290, 84, 320, 25);
        add(titulo);

        JPanel formulario = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
        };
        formulario.setOpaque(false);
        formulario.setLayout(null);
        formulario.setBackground(new Color(217, 217, 217));
        formulario.setBounds(282, 128, 336, 322);
        add(formulario);

        agregarEtiqueta(formulario, "Nombre de la sala:", 18);
        txtNombreSala = new JTextField();
        txtNombreSala.setFont(new Font("Arial", Font.PLAIN, 11));
        txtNombreSala.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)));
        txtNombreSala.setBounds(73, 41, 190, 26);
        formulario.add(txtNombreSala);

        agregarEtiqueta(formulario, "Número de fichas por jugador:", 77);
        selectorFichas = new SelectorNumero(4, 3, 6);
        selectorFichas.setBounds(124, 101, 88, 26);
        formulario.add(selectorFichas);
        agregarEtiqueta(formulario, "Número de casillas seguras por ala:", 139);
        selectorSeguras = new SelectorNumero(3, 1, 5);
        selectorSeguras.setBounds(124, 163, 88, 26);
        formulario.add(selectorSeguras);
        agregarEtiqueta(formulario, "Número del dado para salir del círculo de inicio:", 201);
        selectorDado = new SelectorNumero(5, 1, 6);
        selectorDado.setBounds(124, 225, 88, 26);
        formulario.add(selectorDado);

        btnCrear = Estilo.crearBoton("Crear Partida", Estilo.MORADO, 13);
        btnCrear.setBounds(43, 270, 117, 28);
        btnCrear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmarConfiguracion(getNombreSala(), getCantidadFichas(), getCasillasSeguras(), getNumDadoSalida());
            }
        });
        formulario.add(btnCrear);
        btnCancelar = Estilo.crearBoton("Cancelar", Estilo.ROJO, 13);
        btnCancelar.setBounds(175, 270, 117, 28);
        formulario.add(btnCancelar);

        lblMensaje = new JTextArea();
        lblMensaje.setEditable(false);
        lblMensaje.setOpaque(false);
        lblMensaje.setLineWrap(true);
        lblMensaje.setWrapStyleWord(true);
        lblMensaje.setFont(new Font("Arial", Font.BOLD, 12));
        lblMensaje.setBounds(240, 463, 420, 39);
        add(lblMensaje);
    }

    private void agregarEtiqueta(JPanel formulario, String texto, int posicionY) {
        JLabel etiqueta = new JLabel(texto, SwingConstants.CENTER);
        etiqueta.setFont(new Font("Arial", Font.BOLD, 10));
        etiqueta.setForeground(Color.BLACK);
        etiqueta.setBounds(10, posicionY, 316, 19);
        formulario.add(etiqueta);
    }

    public void addCancelarListener(ActionListener escuchador) {
        btnCancelar.addActionListener(escuchador);
    }

    public void confirmarConfiguracion(String nombreSala, int cantidadFichas, int casillasSeguras, int numDadoSalida) {
        control.procesarConfiguracion(nombreSala, cantidadFichas, casillasSeguras, numDadoSalida);
    }

    public void mostrarFormularioConfiguracion(int fichasDef, int segurasDef, int dadoSalidaDef) {
        txtNombreSala.setText("");
        selectorFichas.setValor(fichasDef);
        selectorSeguras.setValor(segurasDef);
        selectorDado.setValor(dadoSalidaDef);
        lblMensaje.setText("");
    }

    public void mostrarErrorValidacion(String mensaje) {
        lblMensaje.setForeground(new Color(255, 235, 180));
        lblMensaje.setText(mensaje);
    }

    public void mostrarMensajeExito(String mensaje) {
        lblMensaje.setForeground(Color.WHITE);
        lblMensaje.setText(mensaje);
    }

    public void presionarOK() {
        control.confirmarLecturaExito();
    }

    @Override
    public void actualizar() {
        if (idAnterior != null && modelo.getIdPartida() == null) {
            mostrarFormularioConfiguracion(4, 3, 5);
        }
        idAnterior = modelo.getIdPartida();
        boolean editable = modelo.getIdPartida() == null && !modelo.isPendiente();
        txtNombreSala.setEnabled(editable);
        selectorFichas.setEnabled(editable);
        selectorSeguras.setEnabled(editable);
        selectorDado.setEnabled(editable);
        btnCrear.setEnabled(editable);
        btnCancelar.setEnabled(editable);
        btnCrear.setText("Crear Partida");
        if (modelo.isPendiente()) {
            btnCrear.setText("Creando…");
        }
        if (modelo.getConfig() != null) {
            ConfiguracionDTO config = modelo.getConfig();
            txtNombreSala.setText(config.getNombreSala());
            selectorFichas.setValor(config.getCantidadFichas());
            selectorSeguras.setValor(config.getCasillasSeguras());
            selectorDado.setValor(config.getNumDadoSalida());
        }
        if (modelo.isError()) {
            mostrarErrorValidacion(modelo.getMensaje());
        } else {
            lblMensaje.setText("");
        }
    }

    public String getNombreSala() {
        return txtNombreSala.getText();
    }

    public int getCantidadFichas() {
        return selectorFichas.getValor();
    }

    public int getCasillasSeguras() {
        return selectorSeguras.getValor();
    }

    public int getNumDadoSalida() {
        return selectorDado.getValor();
    }

    public void setUsuario(String usuario) {
        lblUsuario.setText(usuario);
    }
}
