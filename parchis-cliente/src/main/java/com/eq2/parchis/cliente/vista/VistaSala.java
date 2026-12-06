package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlConexion;
import com.eq2.parchis.cliente.control.IControlConfigurarUsuario;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.IObservador;
import com.eq2.parchis.cliente.modelo.SolicitudEntrante;
import com.eq2.parchis.cliente.modelo.EstadoConexion;
import com.eq2.parchis.comunes.dtos.ConfiguracionPartidaDTO;
import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;
import com.eq2.parchis.comunes.red.ConfiguracionRed;

import javax.swing.*;
import java.awt.*;

/**
 * Vista del CU Conectar partida: datos de conexión, jugadores en la sala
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
    private JScrollPane listaJugadores;
    private final DefaultListModel<SolicitudEntrante> solicitudes = new DefaultListModel<>();
    private final JList<SolicitudEntrante> lstSolicitudes = new JList<>(solicitudes);
    private final JButton btnAceptar = new JButton("Aceptar");
    private final JPanel panelSolicitudes = new JPanel(new BorderLayout(5, 5));
    private final JPanel centro = new JPanel();
    private JPanel panelConfiguracion;
    private final JButton btnIniciar = new JButton("Iniciar partida");
    private final JButton btnInicio = new JButton("Inicio");
    private final JLabel lblNombreSala = new JLabel("Sala de Parchís");
    private final JLabel lblFichas = new JLabel("4");
    private final JLabel lblCasillasSeguras = new JLabel("4");
    private final JLabel lblDadoSalida = new JLabel("5");
    private boolean configuracionPendiente;
    private Runnable accionVolverInicio = () -> { };
    private IControlConfigurarUsuario controlConfiguracionUsuario;
    private VistaConfiguracionUsuario vistaConfiguracionUsuario;
    private final JButton btnConfigurarUsuario = new JButton("Configurar usuario");

    public VistaSala(IControlConexion control, IModeloCliente modelo, IControlConfigurarUsuario controlConfiguracionUsuario ) {
        this.control = control;
        this.modelo = modelo;
        this.controlConfiguracionUsuario = controlConfiguracionUsuario;
        inicializarComponentes();
        modelo.agregarObserver(this);
        cargarConfiguracion(modelo.getConfiguracionPartida());
        refrescar();
    }

    private void inicializarComponentes() {
        setTitle("Parchís - Sala");
        setSize(900, 420);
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

        listaJugadores = new JScrollPane(new JList<>(jugadores));
        listaJugadores.setBorder(BorderFactory.createTitledBorder("Jugadores en la sala"));

        panelSolicitudes.setBorder(BorderFactory.createTitledBorder("Solicitudes de ingreso"));
        panelSolicitudes.add(new JScrollPane(lstSolicitudes), BorderLayout.CENTER);
        panelSolicitudes.add(btnAceptar, BorderLayout.SOUTH);
        btnAceptar.addActionListener(e -> aceptarSeleccionada());

        panelConfiguracion = crearPanelConfiguracion();
        centro.setLayout(new GridLayout(1, 1, 10, 10));
        centro.add(listaJugadores);

        JPanel principal = new JPanel(new BorderLayout(10, 10));
        principal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        principal.add(conexion, BorderLayout.NORTH);
        principal.add(centro, BorderLayout.CENTER);
        JPanel pie = new JPanel(new BorderLayout(10, 0));
        pie.add(btnInicio, BorderLayout.WEST);
        pie.add(lblEstado, BorderLayout.CENTER);
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelAcciones.setOpaque(false);
        panelAcciones.add(btnConfigurarUsuario);
        panelAcciones.add(btnIniciar);
        pie.add(panelAcciones, BorderLayout.EAST);
        btnConfigurarUsuario.addActionListener(e -> abrirConfiguracionUsuario());
        btnInicio.addActionListener(e -> accionVolverInicio.run());
        btnIniciar.addActionListener(e -> control.iniciarPartida());

        principal.add(pie, BorderLayout.SOUTH);
        setContentPane(principal);
    }

    public void setAccionVolverInicio(Runnable accion) {
        accionVolverInicio = accion != null ? accion : () -> { };
    }

    public void mostrarConexionParaUnirse() {
        configuracionPendiente = false;
        txtNombre.setText("");
        txtHost.setText("localhost");
        txtPuerto.setText(String.valueOf(ConfiguracionRed.PUERTO_POR_DEFECTO));
        refrescar();
    }

    public void prepararCreacion(String nombre, String host, int puerto) {
        txtNombre.setText(nombre);
        txtHost.setText(host);
        txtPuerto.setText(String.valueOf(puerto));
        configuracionPendiente = true;
        refrescar();
    }

    private JPanel crearPanelConfiguracion() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 5, 8));
        panel.setBorder(BorderFactory.createTitledBorder("Configuración de la partida"));
        panel.add(lblNombreSala);
        panel.add(lblFichas);
        panel.add(lblCasillasSeguras);
        panel.add(lblDadoSalida);
        return panel;
    }

    private void cargarConfiguracion(ConfiguracionPartidaDTO configuracion) {
        if (configuracion == null) return;
        lblNombreSala.setText("Sala: " + configuracion.getNombreSala());
        lblFichas.setText("Fichas por jugador: " + configuracion.getFichasPorJugador());
        lblCasillasSeguras.setText("Casillas seguras por ala: " + configuracion.getCasillasSegurasPorAla());
        lblDadoSalida.setText("Dado para salir: " + configuracion.getValorParaSalirBase());
        setTitle("Parchís - " + configuracion.getNombreSala());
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
        if (tipo == TipoActualizacionModelo.USUARIO_CONFIGURADO) {
            SwingUtilities.invokeLater(this::refrescar);
            return;
        }
        if (tipo == TipoActualizacionModelo.CONFIGURACION_ACTUALIZADA) {
            cargarConfiguracion(modelo.getConfiguracionPartida());
            configuracionPendiente = false;
        } else if (tipo == TipoActualizacionModelo.CONFIGURACION_RECHAZADA) {
            configuracionPendiente = false;
        } else if (tipo == TipoActualizacionModelo.SALA_ACTUALIZADA
                && !configuracionPendiente) {
            cargarConfiguracion(modelo.getConfiguracionPartida());
        }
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
        btnInicio.setVisible(desconectado);
        lblEstado.setText(textoEstado());

        jugadores.clear();
        for (JugadorDTO jugador : modelo.getJugadores()) {
            boolean esAnfitrion = jugador.equals(modelo.getAnfitrion());
            boolean esLocal = jugador.equals(modelo.getJugadorLocal());
            jugadores.addElement(jugador + (esAnfitrion ? " - anfitrión" : "") + (esLocal ? " (tú)" : ""));
        }

        solicitudes.clear();
        modelo.getSolicitudesEntrantes().forEach(solicitudes::addElement);
        boolean enSala = modelo.getEstadoConexion() == EstadoConexion.EN_SALA
                || modelo.getEstadoConexion() == EstadoConexion.EN_PARTIDA;
        panelConfiguracion.setVisible(enSala);
        panelSolicitudes.setVisible(enSala && modelo.esAnfitrion());
        btnIniciar.setVisible(modelo.esAnfitrion());
        btnIniciar.setEnabled(modelo.puedeIniciarPartida() && !configuracionPendiente);

        centro.removeAll();
        centro.add(listaJugadores);
        if (enSala && modelo.esAnfitrion()) {
            centro.add(panelSolicitudes);
        }
        if (enSala) {
            centro.add(panelConfiguracion);
        }
        centro.setLayout(new GridLayout(1, centro.getComponentCount(), 10, 10));
        centro.revalidate();
        centro.repaint();
        btnConfigurarUsuario.setEnabled(controlConfiguracionUsuario != null
                && modelo.getJugadorLocal() != null
                && modelo.getEstadoConexion()
                == EstadoConexion.EN_SALA
        );
    }

    // Deja de observar el modelo y cierra la ventana.
    public void cerrar() {
        if (vistaConfiguracionUsuario != null) {
            vistaConfiguracionUsuario.dispose();
        }
        modelo.eliminarObserver(this);
        dispose();
    }

    private void abrirConfiguracionUsuario() {
        if (controlConfiguracionUsuario == null
                || modelo.getJugadorLocal() == null
                || modelo.getEstadoConexion()
                != EstadoConexion.EN_SALA) {

            return;
        }

        if (vistaConfiguracionUsuario != null && vistaConfiguracionUsuario.isDisplayable()) {
            vistaConfiguracionUsuario.toFront();
            return;
        }
        vistaConfiguracionUsuario = new VistaConfiguracionUsuario(
                this,
                controlConfiguracionUsuario,
                modelo
        );
        vistaConfiguracionUsuario.setVisible(true);
    }

    private String textoEstado() {
        return switch (modelo.getEstadoConexion()) {
            case DESCONECTADO -> "Sin conectar.";
            case ESPERANDO_CONFIRMACION -> "Esperando a que el anfitrión te acepte...";
            case EN_SALA -> textoSala();
            case ERROR_CONEXION -> modelo.getMensajeError() != null
                    ? modelo.getMensajeError()
                    : "No se pudo conectar con el servidor.";
            case SOLICITUD_RECHAZADA -> "Tu solicitud fue rechazada.";
            case EN_PARTIDA -> "La partida comenzó.";
        };
    }

    private String textoSala() {
        if (modelo.getMensajeError() != null) {
            return "No se pudo guardar la configuración: " + modelo.getMensajeError();
        }
        if (!modelo.esAnfitrion()) {
            return "Estás en la sala. Espera a que el anfitrión inicie la partida.";
        }
        if (!modelo.puedeIniciarPartida()) {
            return "Eres el anfitrión. Se necesitan al menos 2 jugadores para iniciar.";
        }
        return configuracionPendiente
                ? "Guardando la configuración de la partida..."
                : "Eres el anfitrión. Puedes iniciar la partida.";
    }
}
