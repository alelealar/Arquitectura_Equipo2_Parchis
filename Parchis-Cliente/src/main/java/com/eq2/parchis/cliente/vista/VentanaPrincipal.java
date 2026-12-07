package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlConexion;
import com.eq2.parchis.cliente.modelo.EstadoConexion;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.IObservador;
import com.eq2.parchis.comunes.dtos.ConfiguracionPartidaDTO;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;
import com.eq2.parchis.comunes.red.ConfiguracionRed;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Objects;

/** Coordina las pantallas Inicio, Configurar Partida, Unirse y Solicitud enviada. */
public class VentanaPrincipal extends JFrame implements IObservador {
    private static final String INICIO = "inicio";
    private static final String CONFIGURACION = "configuracion";
    private static final String UNIRSE = "unirse";
    private static final String ESPERANDO = "esperando";

    private final IControlConexion control;
    private final IModeloCliente modelo;
    private final VistaSala vistaSala;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final VistaInicio vistaInicio;
    private final VistaConfiguracion vistaConfiguracion;
    private final PanelUnirseSala panelUnirseSala;
    private final PanelSolicitudEnviada panelSolicitudEnviada;

    public VentanaPrincipal(IControlConexion control, VistaSala vistaSala) {
        this(control, null, vistaSala);
    }

    public VentanaPrincipal(IControlConexion control, IModeloCliente modelo, VistaSala vistaSala) {
        this.control = control;
        this.modelo = modelo;
        this.vistaSala = vistaSala;
        setTitle("Parchís");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        contenido.setPreferredSize(new Dimension(900, 510));
        vistaInicio = new VistaInicio(this);
        vistaConfiguracion = new VistaConfiguracion();
        panelUnirseSala = new PanelUnirseSala();
        panelSolicitudEnviada = new PanelSolicitudEnviada();

        contenido.add(vistaInicio, INICIO);
        contenido.add(vistaConfiguracion, CONFIGURACION);
        contenido.add(panelUnirseSala, UNIRSE);
        contenido.add(panelSolicitudEnviada, ESPERANDO);
        setContentPane(contenido);

        vistaConfiguracion.setUsuario(vistaInicio.getUsuario());
        vistaConfiguracion.addCancelarListener(e -> mostrarInicio());
        vistaConfiguracion.addCrearListener(e -> crearPartida());
        if (this.vistaSala != null) {
            this.vistaSala.setVisible(false);
            this.vistaSala.setAccionVolverInicio(this::volverDesdeSala);
        }

        if (this.modelo != null) {
            this.modelo.agregarObserver(this);
        }

        pack();
        setLocationRelativeTo(null);
        mostrarInicio();
    }

    public void mostrarInicio() {
        if (vistaSala != null) {
            vistaSala.setVisible(false);
        }
        vistaConfiguracion.limpiar();
        tarjetas.show(contenido, INICIO);
        setVisible(true);
        toFront();
    }

    public void mostrarConfiguracion() {
        if (vistaSala != null) {
            vistaSala.setVisible(false);
        }
        vistaConfiguracion.setUsuario(vistaInicio.getUsuario());
        vistaConfiguracion.limpiar();
        tarjetas.show(contenido, CONFIGURACION);
        setVisible(true);
    }

    public void unirse() {
        if (vistaSala != null) {
            vistaSala.mostrarConexionParaUnirse();
            vistaSala.setVisible(false);
        }
        String usuarioActual = vistaInicio.getUsuario();
        panelUnirseSala.preparar(usuarioActual);
        tarjetas.show(contenido, UNIRSE);
        setVisible(true);
        toFront();
    }

    public void mostrarSolicitudEnviada() {
        if (vistaSala != null) {
            vistaSala.setVisible(false);
        }
        tarjetas.show(contenido, ESPERANDO);
        setVisible(true);
        toFront();
    }

    public void cambiarUsuario(String nombre) {
        vistaInicio.setUsuario(nombre);
        vistaConfiguracion.setUsuario(nombre);
        panelUnirseSala.setNombreJugador(nombre);
    }

    private void enviarSolicitudUnion(String nombreJugador, String host, int puerto) {
        if (control == null) {
            JOptionPane.showMessageDialog(this, "Control de conexión no disponible.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (vistaSala != null) {
            vistaSala.setVisible(false);
        }
        control.solicitarConexion(nombreJugador, host, puerto);
        mostrarSolicitudEnviada();
    }

    private void cancelarSolicitudUnion() {
        if (control != null) {
            control.cancelarCreacion();
        }
        mostrarInicio();
    }

    private void crearPartida() {
        String nombreSala = vistaConfiguracion.getNombreSala().trim();
        String jugador = vistaConfiguracion.getNombreJugador().trim();
        String host = vistaConfiguracion.getHost().trim();
        int puerto;
        try {
            puerto = Integer.parseInt(vistaConfiguracion.getPuerto().trim());
        } catch (NumberFormatException ex) {
            vistaConfiguracion.mostrarError("El puerto debe ser un número entre 1 y 65535.");
            return;
        }
        if (nombreSala.isEmpty() || nombreSala.length() > 60) {
            vistaConfiguracion.mostrarError("El nombre de la sala debe tener entre 1 y 60 caracteres.");
            return;
        }
        if (jugador.isEmpty() || host.isEmpty() || puerto < 1 || puerto > 65535) {
            vistaConfiguracion.mostrarError("Completa tu nombre, el host y un puerto válido.");
            return;
        }

        ConfiguracionPartidaDTO configuracion = new ConfiguracionPartidaDTO(
                nombreSala,
                vistaConfiguracion.getCantidadFichas(),
                vistaConfiguracion.getCasillasSeguras(),
                vistaConfiguracion.getDadoSalida());
        if (vistaSala != null) {
            vistaSala.prepararCreacion(jugador, host, puerto);
            vistaSala.setVisible(false);
        }
        setVisible(false);
        control.crearPartida(jugador, host, puerto, configuracion);
    }

    private void volverDesdeSala() {
        if (control != null) {
            control.cancelarCreacion();
        }
        if (vistaSala != null) {
            vistaSala.setVisible(false);
        }
        mostrarInicio();
    }

    @Override
    public void actualizar(TipoActualizacionModelo tipo) {
        if (modelo == null) {
            return;
        }
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> actualizar(tipo));
            return;
        }
        if (vistaSala != null) {
            vistaSala.setVisible(false);
        }
        EstadoConexion estado = modelo.getEstadoConexion();
        if (estado == EstadoConexion.EN_SALA || estado == EstadoConexion.EN_PARTIDA
                || tipo == TipoActualizacionModelo.PARTIDA_INICIADA) {
            setVisible(false);
        } else if (estado == EstadoConexion.ESPERANDO_CONFIRMACION) {
            tarjetas.show(contenido, ESPERANDO);
            setVisible(true);
        } else if (estado == EstadoConexion.SOLICITUD_RECHAZADA || estado == EstadoConexion.ERROR_CONEXION) {
            String msg = modelo.getMensajeError() != null ? modelo.getMensajeError() : "La solicitud fue rechazada o no se pudo conectar.";
            JOptionPane.showMessageDialog(this, msg, "Unirse a partida", JOptionPane.WARNING_MESSAGE);
            tarjetas.show(contenido, UNIRSE);
            setVisible(true);
        }
    }

    private class PanelUnirseSala extends JPanel {
        private final JTextField txtNombre = new JTextField(16);
        private final JTextField txtDireccion = new JTextField("localhost:" + ConfiguracionRed.PUERTO_POR_DEFECTO, 22);

        PanelUnirseSala() {
            setLayout(new BorderLayout());

            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new javax.swing.BoxLayout(centro, javax.swing.BoxLayout.Y_AXIS));
            centro.setBorder(BorderFactory.createEmptyBorder(28, 40, 20, 40));

            JLabel lblTitulo = new JLabel("PARCHIS", SwingConstants.CENTER);
            lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 42));
            lblTitulo.setForeground(Color.WHITE);
            lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel tarjeta = new JPanel();
            tarjeta.setBackground(new Color(214, 214, 214));
            tarjeta.setBorder(BorderFactory.createEmptyBorder(22, 36, 22, 36));
            tarjeta.setLayout(new javax.swing.BoxLayout(tarjeta, javax.swing.BoxLayout.Y_AXIS));
            tarjeta.setMaximumSize(new Dimension(460, 230));
            tarjeta.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblNombre = new JLabel("Nombre del jugador:");
            lblNombre.setFont(new Font("SansSerif", Font.BOLD, 13));
            lblNombre.setForeground(new Color(35, 35, 35));
            lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

            txtNombre.setFont(new Font("SansSerif", Font.PLAIN, 14));
            txtNombre.setMaximumSize(new Dimension(280, 32));
            txtNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblDir = new JLabel("Ingrese la direccion de la sala:");
            lblDir.setFont(new Font("SansSerif", Font.BOLD, 14));
            lblDir.setForeground(new Color(35, 35, 35));
            lblDir.setAlignmentX(Component.CENTER_ALIGNMENT);
            lblDir.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));

            txtDireccion.setFont(new Font("SansSerif", Font.PLAIN, 14));
            txtDireccion.setMaximumSize(new Dimension(280, 34));
            txtDireccion.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton btnUnirse = new JButton("Unirse a Partida");
            btnUnirse.setBackground(new Color(98, 0, 179));
            btnUnirse.setForeground(Color.WHITE);
            btnUnirse.setFont(new Font("SansSerif", Font.BOLD, 14));
            btnUnirse.setFocusPainted(false);
            btnUnirse.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnUnirse.addActionListener(e -> confirmarUnion());

            JPanel filaBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
            filaBtn.setOpaque(false);
            filaBtn.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
            filaBtn.add(btnUnirse);

            tarjeta.add(lblNombre);
            tarjeta.add(txtNombre);
            tarjeta.add(lblDir);
            tarjeta.add(txtDireccion);
            tarjeta.add(filaBtn);

            JButton btnAtras = new JButton("Atras");
            btnAtras.setBackground(new Color(62, 130, 82));
            btnAtras.setForeground(Color.WHITE);
            btnAtras.setFont(new Font("SansSerif", Font.BOLD, 13));
            btnAtras.setFocusPainted(false);
            btnAtras.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnAtras.addActionListener(e -> mostrarInicio());

            JPanel filaAtras = new JPanel(new FlowLayout(FlowLayout.CENTER));
            filaAtras.setOpaque(false);
            filaAtras.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
            filaAtras.add(btnAtras);

            centro.add(lblTitulo);
            centro.add(javax.swing.Box.createVerticalStrut(18));
            centro.add(tarjeta);
            centro.add(filaAtras);

            add(centro, BorderLayout.CENTER);
        }

        void preparar(String usuario) {
            if (usuario != null && !usuario.isBlank()) {
                txtNombre.setText(usuario.trim());
            } else if (modelo != null && modelo.getNombreJugador() != null && !modelo.getNombreJugador().isBlank()) {
                txtNombre.setText(modelo.getNombreJugador().trim());
            }
            if (txtDireccion.getText().isBlank()) {
                txtDireccion.setText("localhost:" + ConfiguracionRed.PUERTO_POR_DEFECTO);
            }
        }

        void setNombreJugador(String nombre) {
            if (nombre != null && !nombre.isBlank()) {
                txtNombre.setText(nombre.trim());
            }
        }

        private void confirmarUnion() {
            String nombre = txtNombre.getText().trim();
            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(VentanaPrincipal.this, "Ingresa tu nombre para unirte.", "Dato faltante", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String dir = txtDireccion.getText().trim();
            if (dir.isEmpty()) {
                JOptionPane.showMessageDialog(VentanaPrincipal.this, "Ingresa la dirección de la sala.", "Dato faltante", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String host = "localhost";
            int puerto = ConfiguracionRed.PUERTO_POR_DEFECTO;
            try {
                if (dir.contains(":")) {
                    String[] partes = dir.split(":", 2);
                    host = partes[0].trim();
                    puerto = Integer.parseInt(partes[1].trim());
                } else {
                    host = dir;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(VentanaPrincipal.this, "El puerto en la dirección no es válido.", "Dirección inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (host.isEmpty() || puerto < 1 || puerto > 65535) {
                JOptionPane.showMessageDialog(VentanaPrincipal.this, "Ingresa un host y puerto válidos.", "Dirección inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }
            enviarSolicitudUnion(nombre, host, puerto);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint gp = new GradientPaint(0, 0, new Color(72, 229, 154), 0, getHeight(), new Color(11, 56, 122));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private class PanelSolicitudEnviada extends JPanel {
        PanelSolicitudEnviada() {
            setLayout(new BorderLayout());

            JPanel centro = new JPanel();
            centro.setOpaque(false);
            centro.setLayout(new javax.swing.BoxLayout(centro, javax.swing.BoxLayout.Y_AXIS));
            centro.setBorder(BorderFactory.createEmptyBorder(36, 40, 30, 40));

            JLabel lblTitulo = new JLabel("PARCHIS", SwingConstants.CENTER);
            lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 44));
            lblTitulo.setForeground(Color.WHITE);
            lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JPanel caja = new JPanel();
            caja.setBackground(new Color(98, 0, 179));
            caja.setBorder(BorderFactory.createEmptyBorder(36, 56, 36, 56));
            caja.setLayout(new javax.swing.BoxLayout(caja, javax.swing.BoxLayout.Y_AXIS));
            caja.setMaximumSize(new Dimension(520, 250));
            caja.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblEnviada = new JLabel("Solicitud enviada", SwingConstants.CENTER);
            lblEnviada.setFont(new Font("SansSerif", Font.BOLD, 28));
            lblEnviada.setForeground(Color.WHITE);
            lblEnviada.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblEsperando = new JLabel("Esperando...", SwingConstants.CENTER);
            lblEsperando.setFont(new Font("SansSerif", Font.ITALIC, 18));
            lblEsperando.setForeground(new Color(235, 235, 245));
            lblEsperando.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton btnCancelar = new JButton("Cancelar");
            btnCancelar.setBackground(new Color(158, 0, 0));
            btnCancelar.setForeground(Color.WHITE);
            btnCancelar.setFont(new Font("SansSerif", Font.BOLD, 14));
            btnCancelar.setFocusPainted(false);
            btnCancelar.setAlignmentX(Component.CENTER_ALIGNMENT);
            btnCancelar.addActionListener(e -> cancelarSolicitudUnion());

            JPanel filaBtn = new JPanel(new FlowLayout(FlowLayout.CENTER));
            filaBtn.setOpaque(false);
            filaBtn.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
            filaBtn.add(btnCancelar);

            caja.add(lblEnviada);
            caja.add(javax.swing.Box.createVerticalStrut(10));
            caja.add(lblEsperando);
            caja.add(filaBtn);

            centro.add(lblTitulo);
            centro.add(javax.swing.Box.createVerticalStrut(26));
            centro.add(caja);

            add(centro, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint gp = new GradientPaint(0, 0, new Color(72, 229, 154), 0, getHeight(), new Color(11, 56, 122));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}