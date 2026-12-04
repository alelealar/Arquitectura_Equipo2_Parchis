package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlConexion;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.IObservador;
import com.eq2.parchis.cliente.modelo.SolicitudEntrante;
import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;
import com.eq2.parchis.comunes.red.ConfiguracionRed;

import javax.swing.*;
import java.awt.*;

/**
 * Vista del CU Conectar partida (H3): datos de conexión, jugadores en la sala
 * y, para el anfitrión, las solicitudes de ingreso.
 */
public class VistaSala extends JFrame implements IObservador {

    private final IControlConexion control;
    private final IModeloCliente modelo;

    private final JTextField txtNombre = new JTextField(12);
    private final JTextField txtHost = new JTextField("localhost", 10);
    private final JTextField txtPuerto = new JTextField(String.valueOf(ConfiguracionRed.PUERTO_POR_DEFECTO), 5);
    private final JButton btnConectar = new JButton("Conectar");
    private final JLabel lblEstado = new JLabel();
    private final DefaultListModel<String> jugadores = new DefaultListModel<>();
    private final DefaultListModel<SolicitudEntrante> solicitudes = new DefaultListModel<>();
    private final JList<SolicitudEntrante> lstSolicitudes = new JList<>(solicitudes);
    private final JButton btnAceptar = new JButton("Aceptar");
    private final JPanel panelSolicitudes = new JPanel(new BorderLayout(5, 5));
    private final JButton btnIniciar = new JButton("Iniciar partida");

    public VistaSala(IControlConexion control, IModeloCliente modelo) {
        this.control = control;
        this.modelo = modelo;
        inicializarComponentes();
        modelo.agregarObserver(this);
        refrescar();
    }

    private void inicializarComponentes() {
        setTitle("Parchís - Sala");
        setSize(560, 360);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel conexion = new JPanel(new FlowLayout(FlowLayout.LEFT));
        conexion.add(new JLabel("Nombre:"));
        conexion.add(txtNombre);
        conexion.add(new JLabel("Host:"));
        conexion.add(txtHost);
        conexion.add(new JLabel("Puerto:"));
        conexion.add(txtPuerto);
        conexion.add(btnConectar);
        btnConectar.addActionListener(e -> conectar());

        JScrollPane listaJugadores = new JScrollPane(new JList<>(jugadores));
        listaJugadores.setBorder(BorderFactory.createTitledBorder("Jugadores en la sala"));

        panelSolicitudes.setBorder(BorderFactory.createTitledBorder("Solicitudes de ingreso"));
        panelSolicitudes.add(new JScrollPane(lstSolicitudes), BorderLayout.CENTER);
        panelSolicitudes.add(btnAceptar, BorderLayout.SOUTH);
        btnAceptar.addActionListener(e -> aceptarSeleccionada());

        JPanel centro = new JPanel(new GridLayout(1, 2, 10, 10));
        centro.add(listaJugadores);
        centro.add(panelSolicitudes);

        JPanel principal = new JPanel(new BorderLayout(10, 10));
        principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        principal.add(conexion, BorderLayout.NORTH);
        principal.add(centro, BorderLayout.CENTER);
        JPanel pie = new JPanel(new BorderLayout(10, 0));
        pie.add(lblEstado, BorderLayout.CENTER);
        pie.add(btnIniciar, BorderLayout.EAST);
        btnIniciar.addActionListener(e -> control.iniciarPartida());

        principal.add(pie, BorderLayout.SOUTH);
        setContentPane(principal);
    }

    private void conectar() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            lblEstado.setText("Escribe tu nombre.");
            return;
        }
        int puerto;
        try {
            puerto = Integer.parseInt(txtPuerto.getText().trim());
        } catch (NumberFormatException e) {
            lblEstado.setText("El puerto debe ser un número.");
            return;
        }
        control.solicitarConexion(nombre, txtHost.getText().trim(), puerto);
    }

    private void aceptarSeleccionada() {
        SolicitudEntrante seleccionada = lstSolicitudes.getSelectedValue();
        if (seleccionada != null) {
            control.responderSolicitud(seleccionada.getIdSolicitud(), true);
        }
    }

    @Override
    public void actualizar(TipoActualizacionModelo tipo) {
        refrescar();
    }

    private void refrescar() {
        boolean desconectado = switch (modelo.getEstadoConexion()) {
            case DESCONECTADO, ERROR_CONEXION, SOLICITUD_RECHAZADA -> true;
            default -> false;
        };
        txtNombre.setEnabled(desconectado);
        txtHost.setEnabled(desconectado);
        txtPuerto.setEnabled(desconectado);
        btnConectar.setEnabled(desconectado);
        lblEstado.setText(textoEstado());

        jugadores.clear();
        for (JugadorDTO jugador : modelo.getJugadores()) {
            boolean esAnfitrion = jugador.equals(modelo.getAnfitrion());
            boolean esLocal = jugador.equals(modelo.getJugadorLocal());
            jugadores.addElement(jugador + (esAnfitrion ? " - anfitrión" : "") + (esLocal ? " (tú)" : ""));
        }

        solicitudes.clear();
        modelo.getSolicitudesEntrantes().forEach(solicitudes::addElement);
        panelSolicitudes.setVisible(modelo.esAnfitrion());
        btnIniciar.setVisible(modelo.esAnfitrion());
        btnIniciar.setEnabled(modelo.puedeIniciarPartida());
    }

    // Deja de observar el modelo y cierra la ventana.
    public void cerrar() {
        modelo.eliminarObserver(this);
        dispose();
    }

    private String textoEstado() {
        return switch (modelo.getEstadoConexion()) {
            case DESCONECTADO -> "Sin conectar.";
            case ESPERANDO_CONFIRMACION -> "Esperando a que el anfitrión te acepte...";
            case EN_SALA -> textoSala();
            case ERROR_CONEXION -> "No se pudo conectar con el servidor.";
            case SOLICITUD_RECHAZADA -> "Tu solicitud fue rechazada.";
            case EN_PARTIDA -> "La partida comenzó.";
        };
    }

    private String textoSala() {
        if (modelo.getMensajeError() != null) {
            return "No se pudo iniciar la partida: " + modelo.getMensajeError();
        }
        if (!modelo.esAnfitrion()) {
            return "Estás en la sala. Espera a que el anfitrión inicie la partida.";
        }
        return modelo.puedeIniciarPartida()
                ? "Eres el anfitrión. Puedes iniciar la partida."
                : "Eres el anfitrión. Se necesitan al menos 2 jugadores para iniciar.";
    }
}
