package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlConfigurarUsuario;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.IObservador;
import com.eq2.parchis.cliente.modelo.EstadoConexion;
import com.eq2.parchis.comunes.catalogos.CatalogoAvatares;
import com.eq2.parchis.comunes.catalogos.CatalogoColores;
import com.eq2.parchis.comunes.dtos.JugadorDTO;
import com.eq2.parchis.comunes.dtos.UsuarioConfiguradoDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URL;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Vista para personalizar el color y avatar del jugador.
 *
 */
public class VistaConfiguracionUsuario extends JDialog implements IObservador {

    private final IControlConfigurarUsuario controlador;
    private final IModeloCliente modelo;

    private ColorJugador colorSeleccionado;
    private String avatarSeleccionado;

    private boolean solicitudPendiente;

    private final Color fondo = new Color(24, 34, 53);
    private final Color fondoPanel = new Color(41, 54, 75);

    private final JLabel lblNombre = new JLabel();
    private final JLabel lblAvatar = new JLabel();
    private final JLabel lblEstado = new JLabel(" ");

    private final JButton btnGuardar =
            Estilo.crearBoton(
                    "Guardar cambios",
                    new Color(21, 128, 61),
                    14
            );

    private final JButton btnCancelar =
            Estilo.crearBoton(
                    "Cancelar",
                    new Color(71, 85, 105),
                    14
            );

    private final Map<String, JButton> botonesAvatares = new HashMap<>();
    private final Map<ColorJugador, JButton> botonesColores = new EnumMap<>(ColorJugador.class);
    private final JComboBox<JugadorDTO> cmbJugadores = new JComboBox<>();
    private final JLabel lblAvatarPreferencia = new JLabel();
    private final JLabel lblNombrePreferencia = new JLabel();
    private final JLabel lblColorPreferencia = new JLabel();
    private final JLabel lblEstadoPreferencias = new JLabel(" ");
    private final Map<ColorJugador, JButton> botonesPreferencias = new EnumMap<>(ColorJugador.class);
    private final JButton btnEliminarPreferencia = Estilo.crearBoton("Eliminar preferencia", new Color(185, 28, 28), 13);
    private final JButton btnRestablecerPreferencias = Estilo.crearBoton("Restablecer todas", new Color(71, 85, 105), 13);
    private boolean actualizandoJugadores;

    public VistaConfiguracionUsuario(JFrame propietario, IControlConfigurarUsuario controlador, IModeloCliente modelo) {
        super(propietario, "Configurar usuario", false);
        this.controlador = Objects.requireNonNull(controlador);
        this.modelo = Objects.requireNonNull(modelo);

        cargarConfiguracionActual();
        inicializarComponentes();
        actualizarSeleccion();

        modelo.agregarObserver(this);
    }

    private void cargarConfiguracionActual() {

        JugadorDTO jugador = modelo.getJugadorLocal();

        if (jugador == null) {
            throw new IllegalStateException(
                    "No existe un jugador conectado."
            );
        }

        colorSeleccionado = jugador.getColorPersonalizado();

        avatarSeleccionado =
                CatalogoAvatares.esValido(jugador.getAvatar())
                        ? jugador.getAvatar()
                        : CatalogoAvatares.obtenerAvatarPorDefecto();

        lblNombre.setText(jugador.getNombre());
    }

    private void inicializarComponentes() {

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel principal = new JPanel();
        principal.setLayout(new BoxLayout(principal, BoxLayout.Y_AXIS));
        principal.setBackground(fondo);
        principal.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel titulo = crearEtiqueta("CONFIGURAR USUARIO", 24);

        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        principal.add(titulo);
        principal.add(Box.createVerticalStrut(15));

        principal.add(crearPanelVistaPrevia());
        principal.add(Box.createVerticalStrut(15));

        principal.add(crearEtiqueta("Selecciona tu avatar", 16));
        principal.add(Box.createVerticalStrut(8));
        principal.add(crearPanelAvatares());

        principal.add(Box.createVerticalStrut(15));

        principal.add(crearEtiqueta("Selecciona tu color", 16));
        principal.add(Box.createVerticalStrut(8));
        principal.add(crearPanelColores());

        principal.add(Box.createVerticalStrut(10));

        lblEstado.setForeground(Color.WHITE);
        lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

        principal.add(lblEstado);
        principal.add(Box.createVerticalStrut(10));

        principal.add(crearPanelBotones());

        JTabbedPane pestanas = new JTabbedPane();

        pestanas.setFont(new Font("Arial", Font.BOLD, 14));
        pestanas.addTab("Mi usuario", principal);
        pestanas.addTab("Preferencias visuales", crearPanelPreferenciasVisuales());
        pestanas.addChangeListener(e -> {
            if (pestanas.getSelectedIndex() == 1) {
                actualizarJugadoresPreferencias();
                actualizarPreferenciasVisuales();
            }
        });
        setContentPane(pestanas);
        setSize(600, 780);
        setLocationRelativeTo(getOwner());
    }

    private JPanel crearPanelPreferenciasVisuales() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(fondo);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));
        JLabel titulo = crearEtiqueta("PREFERENCIAS VISUALES", 22);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titulo);
        panel.add(Box.createVerticalStrut(15));

        JLabel descripcion = crearEtiqueta(
                "<html><center>"
                        + "Personaliza cómo deseas ver a los demás jugadores."
                        + "<br>Los cambios solo afectan tu pantalla."
                        + "</center></html>",
                13
        );

        descripcion.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(descripcion);
        panel.add(Box.createVerticalStrut(25));
        panel.add(crearEtiqueta("Selecciona un jugador", 16));
        panel.add(Box.createVerticalStrut(8));
        cmbJugadores.setFont(new Font("Arial", Font.PLAIN, 16));
        cmbJugadores.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        cmbJugadores.setRenderer(
                new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice, boolean seleccionado, boolean tieneFoco) {
                        super.getListCellRendererComponent(
                                lista,
                                valor,
                                indice,
                                seleccionado,
                                tieneFoco
                        );
                        if (valor instanceof JugadorDTO jugador) {
                            setText(jugador.getNombre());
                        }
                        return this;
                    }
                });

        cmbJugadores.addActionListener(e -> {
            if (!actualizandoJugadores) {
                lblEstadoPreferencias.setText(" ");
                actualizarPreferenciasVisuales();
            }
        });
        panel.add(cmbJugadores);
        panel.add(Box.createVerticalStrut(20));
        panel.add(crearVistaPreviaPreferencia());
        panel.add(Box.createVerticalStrut(20));
        panel.add(crearEtiqueta("Selecciona un color", 16));
        panel.add(Box.createVerticalStrut(10));
        panel.add(crearPanelColoresPreferencias());
        panel.add(Box.createVerticalStrut(20));
        lblEstadoPreferencias.setForeground(Color.WHITE);
        lblEstadoPreferencias.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblEstadoPreferencias);
        panel.add(Box.createVerticalStrut(15));
        JPanel acciones = new JPanel(new GridLayout(1, 2, 10, 0));
        acciones.setOpaque(false);
        acciones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btnEliminarPreferencia.addActionListener(e -> eliminarPreferenciaSeleccionada());
        btnRestablecerPreferencias.addActionListener(e -> restablecerPreferencias());
        acciones.add(btnEliminarPreferencia);
        acciones.add(btnRestablecerPreferencias);
        panel.add(acciones);
        panel.add(Box.createVerticalGlue());
        JButton btnCerrar = Estilo.crearBoton("Cerrar", new Color(71, 85, 105), 14);
        btnCerrar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnCerrar.addActionListener(e -> dispose());
        panel.add(btnCerrar);
        return panel;
    }

    private JPanel crearVistaPreviaPreferencia() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(fondoPanel);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        lblAvatarPreferencia.setPreferredSize(new Dimension(100, 100));
        lblAvatarPreferencia.setMinimumSize(new Dimension(100, 100));
        lblAvatarPreferencia.setMaximumSize(new Dimension(100, 100));
        lblAvatarPreferencia.setOpaque(true);
        lblAvatarPreferencia.setHorizontalAlignment(SwingConstants.CENTER);
        lblAvatarPreferencia.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblNombrePreferencia.setForeground(Color.WHITE);
        lblNombrePreferencia.setFont(new Font("Arial", Font.BOLD, 20));
        lblNombrePreferencia.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblColorPreferencia.setForeground(Color.WHITE);
        lblColorPreferencia.setFont(new Font("Arial", Font.PLAIN, 14));
        lblColorPreferencia.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(lblAvatarPreferencia);
        panel.add(Box.createVerticalStrut(8));
        panel.add(lblNombrePreferencia);
        panel.add(Box.createVerticalStrut(5));
        panel.add(lblColorPreferencia);
        return panel;
    }

    private JPanel crearPanelColoresPreferencias() {
        JPanel panel = new JPanel(new GridLayout(2, 4, 10, 10));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        for (ColorJugador color : CatalogoColores.obtenerColoresPreferencias()) {
            JButton boton = new JButton(color.name());
            boton.setPreferredSize(new Dimension(100, 60));
            boton.setBackground(obtenerColorAWT(color));
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);
            boton.setFont(new Font("Arial", Font.BOLD, 12));
            boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            boton.addActionListener(e -> asignarPreferenciaSeleccionada(color));
            botonesPreferencias.put(color, boton);
            panel.add(boton);
        }
        return panel;
    }

    private void actualizarJugadoresPreferencias() {
        JugadorDTO anterior = (JugadorDTO) cmbJugadores.getSelectedItem();
        Long idAnterior = anterior != null ? anterior.getIdJugador() : null;
        actualizandoJugadores = true;
        try {
            cmbJugadores.removeAllItems();
            for (JugadorDTO jugador : modelo.getJugadores()) {
                if (!Objects.equals(jugador.getIdJugador(), modelo.getIdJugadorLocal())) {
                    cmbJugadores.addItem(jugador);
                    if (Objects.equals(jugador.getIdJugador(), idAnterior)) {
                        cmbJugadores.setSelectedItem(jugador);
                    }
                }
            }

        } finally {
            actualizandoJugadores = false;
        }
        actualizarPreferenciasVisuales();
    }

    private void actualizarPreferenciasVisuales() {
        JugadorDTO jugador = (JugadorDTO) cmbJugadores.getSelectedItem();
        boolean disponible = jugador != null && !solicitudPendiente && modelo.getEstadoConexion() == EstadoConexion.EN_SALA;
        cmbJugadores.setEnabled(disponible);
        btnRestablecerPreferencias.setEnabled(!solicitudPendiente && modelo.getEstadoConexion() == EstadoConexion.EN_SALA && !modelo.getPreferenciasVisuales().isEmpty());
        if (jugador == null) {
            lblNombrePreferencia.setText("No hay otros jugadores");
            lblColorPreferencia.setText(" ");
            lblAvatarPreferencia.setIcon(null);
            lblAvatarPreferencia.setBackground(fondoPanel);
            botonesPreferencias.forEach((color, boton) -> {
                boton.setEnabled(false);
                boton.setText(color.name());
            });
            btnEliminarPreferencia.setEnabled(false);
            return;
        }
        Long idJugador = jugador.getIdJugador();
        ColorJugador colorVisual = modelo.obtenerColorVisual(idJugador);
        boolean tienePreferencia = modelo.getPreferenciasVisuales().containsKey(idJugador);
        lblNombrePreferencia.setText(jugador.getNombre());
        lblAvatarPreferencia.setIcon(cargarAvatar(jugador.getAvatar(), 85));
        lblAvatarPreferencia.setBackground(obtenerColorAWT(colorVisual));
        lblColorPreferencia.setText(
                colorVisual != null
                        ? colorVisual.name()
                        + (tienePreferencia
                        ? " (Personalizado)"
                        : " (Original)")
                        : "Sin color"
        );
        btnEliminarPreferencia.setEnabled(disponible && tienePreferencia);
        botonesPreferencias.forEach((color, boton) -> {
            boolean ocupado = modelo.estaColorVisualOcupado(idJugador, color);
            boolean seleccionado = color == colorVisual;
            String estado;
            if (ocupado) {
                estado = "Ocupado";
            } else if (seleccionado) {
                estado = "Elegido";
            } else {
                estado = "Disponible";
            }
            boton.setText(
                    "<html><center>"
                            + color.name()
                            + "<br>"
                            + estado
                            + "</center></html>"
            );
            boton.setEnabled(disponible && !ocupado);
            boton.setBackground(ocupado ? obtenerColorAWT(color).darker() : obtenerColorAWT(color));
            boton.setBorder(BorderFactory.createLineBorder(seleccionado ? Color.WHITE : fondoPanel, seleccionado ? 3 : 1));
        });
    }

    private void asignarPreferenciaSeleccionada(ColorJugador color) {
        JugadorDTO jugador = (JugadorDTO) cmbJugadores.getSelectedItem();
        if (jugador == null || solicitudPendiente || modelo.getEstadoConexion() != EstadoConexion.EN_SALA) {
            return;
        }
        try {
            controlador.asignarPreferenciaVisual(jugador.getIdJugador(), color);
            mostrarEstadoPreferencias("Preferencia aplicada correctamente.", false);
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarEstadoPreferencias(e.getMessage(), true);
        }
    }

    private void eliminarPreferenciaSeleccionada() {
        JugadorDTO jugador = (JugadorDTO) cmbJugadores.getSelectedItem();
        if (jugador == null || solicitudPendiente || modelo.getEstadoConexion() != EstadoConexion.EN_SALA) {
            return;
        }
        try {
            controlador.eliminarPreferenciaVisual(jugador.getIdJugador());
            mostrarEstadoPreferencias("Preferencia eliminada correctamente.", false);
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostrarEstadoPreferencias(e.getMessage(), true);
        }
    }

    private void restablecerPreferencias() {
        if (solicitudPendiente || modelo.getEstadoConexion() != EstadoConexion.EN_SALA) {
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Deseas restablecer todas las "
                        + "preferencias visuales?",
                "Restablecer preferencias",
                JOptionPane.YES_NO_OPTION
        );
        if (respuesta == JOptionPane.YES_OPTION) {
            controlador.limpiarPreferenciasVisuales();
            mostrarEstadoPreferencias("Preferencias restablecidas.", false);
        }
    }

    private void mostrarEstadoPreferencias(String mensaje, boolean error) {
        lblEstadoPreferencias.setForeground(error ? new Color(248, 113, 113) : new Color(74, 222, 128));
        lblEstadoPreferencias.setText(mensaje);
    }

    private JPanel crearPanelVistaPrevia() {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(fondoPanel);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        lblAvatar.setPreferredSize(new Dimension(90, 90));
        lblAvatar.setMinimumSize(new Dimension(90, 90));
        lblAvatar.setMaximumSize(new Dimension(90, 90));

        lblAvatar.setHorizontalAlignment(SwingConstants.CENTER);
        lblAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblAvatar.setOpaque(true);
        lblAvatar.setForeground(Color.WHITE);
        lblAvatar.setFont(new Font("Arial", Font.BOLD, 30));

        lblNombre.setForeground(Color.WHITE);
        lblNombre.setFont(new Font("Arial", Font.BOLD, 20));
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(lblAvatar);
        panel.add(Box.createVerticalStrut(8));
        panel.add(lblNombre);

        return panel;
    }

    private JPanel crearPanelAvatares() {

        JPanel panel = new JPanel(new GridLayout(2, 4, 10, 10));
        panel.setOpaque(false);

        for (String avatar : CatalogoAvatares.obtenerAvatares()) {

            JButton boton = new JButton();

            boton.setPreferredSize(new Dimension(95, 75));
            boton.setBackground(fondoPanel);
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);

            boton.setCursor(
                    Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            );

            colocarAvatar(boton, avatar, 55);

            boton.addActionListener(e -> {
                if (!estaAvatarOcupado(avatar)) {
                    avatarSeleccionado = avatar;
                    actualizarSeleccion();
                }
            });

            botonesAvatares.put(avatar, boton);
            panel.add(boton);
        }

        return panel;
    }

    private JPanel crearPanelColores() {
        JPanel panel = new JPanel(new GridLayout(2, 4, 10, 10));
        panel.setOpaque(false);
        for (ColorJugador color : CatalogoColores.obtenerColoresPersonalizables()) {
            JButton boton = new JButton();
            boton.setPreferredSize(new Dimension(100, 55));
            boton.setBackground(obtenerColorAWT(color));
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);
            boton.setFont(new Font("Arial", Font.BOLD, 12));
            boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            boton.addActionListener(e -> {
                if (!estaColorOcupado(color)) {
                    colorSeleccionado = color;
                    actualizarSeleccion();
                }
            });
            botonesColores.put(color, boton);
            panel.add(boton);
        }
        return panel;
    }

    private JPanel crearPanelBotones() {

        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 0));

        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(500, 45));

        btnCancelar.addActionListener(e -> dispose());

        btnGuardar.addActionListener(e -> guardarCambios());

        panel.add(btnCancelar);
        panel.add(btnGuardar);

        return panel;
    }

    private boolean estaColorOcupado(ColorJugador color) {
        return modelo.getJugadores()
                .stream()
                .anyMatch(jugador ->
                        !Objects.equals(
                                jugador.getIdJugador(),
                                modelo.getIdJugadorLocal()
                        ) && jugador.getColorPersonalizado() == color
                );
    }

    private boolean estaAvatarOcupado(String avatar) {
        return modelo.getJugadores()
                .stream()
                .anyMatch(jugador ->
                        !Objects.equals(
                                jugador.getIdJugador(),
                                modelo.getIdJugadorLocal()
                        )
                                && Objects.equals(
                                jugador.getAvatar(),
                                avatar
                        )
                );
    }

    private void actualizarSeleccion() {
        actualizarAvatares();
        actualizarColores();
        actualizarVistaPrevia();
        btnGuardar.setEnabled(
                !solicitudPendiente
                        && modelo.getEstadoConexion()
                        == EstadoConexion.EN_SALA
                        && CatalogoColores.esColorPersonalizable(
                        colorSeleccionado
                )
                        && !estaColorOcupado(colorSeleccionado)
                        && CatalogoAvatares.esValido(
                        avatarSeleccionado
                )
                        && !estaAvatarOcupado(avatarSeleccionado)
        );
        actualizarPreferenciasVisuales();
    }

    private void actualizarAvatares() {
        botonesAvatares.forEach((avatar, boton) -> {
            boolean ocupado = estaAvatarOcupado(avatar);
            boolean seleccionado = Objects.equals(avatar, avatarSeleccionado);
            boton.setBorder(BorderFactory.createLineBorder(
                    ocupado
                            ? new Color(220, 38, 38)
                            : seleccionado
                            ? new Color(96, 165, 250)
                            : new Color(71, 85, 105),
                            seleccionado || ocupado ? 3 : 1
                    )
            );
            boton.setEnabled(!ocupado && !solicitudPendiente);
            boton.setBackground(ocupado ? new Color(60, 60, 60) : fondoPanel);
            boton.setToolTipText(
                    ocupado
                            ? "Avatar ocupado"
                            : seleccionado
                            ? "Avatar seleccionado"
                            : "Avatar disponible"
            );
        });
    }

    private void actualizarColores() {

        botonesColores.forEach((color, boton) -> {

            boolean ocupado = estaColorOcupado(color);
            boolean seleccionado = color == colorSeleccionado;

            String estado;

            if (ocupado) {
                estado = "Ocupado";
            } else if (seleccionado) {
                estado = "Elegido";
            } else {
                estado = "Disponible";
            }

            boton.setText(
                    "<html><center>"
                            + color.name()
                            + "<br>"
                            + estado
                            + "</center></html>"
            );

            boton.setEnabled(!ocupado && !solicitudPendiente);

            boton.setBackground(
                    ocupado
                            ? obtenerColorAWT(color).darker()
                            : obtenerColorAWT(color)
            );

            boton.setBorder(
                    BorderFactory.createLineBorder(
                            seleccionado
                                    ? Color.WHITE
                                    : fondoPanel,
                            seleccionado ? 3 : 1
                    )
            );
        });
    }

    private void actualizarVistaPrevia() {
        lblAvatar.setBackground(obtenerColorAWT(colorSeleccionado));
        ImageIcon icono = cargarAvatar(avatarSeleccionado, 75);
        lblAvatar.setIcon(icono);
        lblAvatar.setText(icono == null ? obtenerTextoAvatar(avatarSeleccionado) : "");
    }

    private void guardarCambios() {
        if (solicitudPendiente) {return;
        }
        if (modelo.getEstadoConexion() != EstadoConexion.EN_SALA) {
            mostrarError("La sala ya no está disponible.");
            return;
        }
        if (!CatalogoColores.esColorPersonalizable(colorSeleccionado)) {
            mostrarError("Selecciona un color válido.");
            return;
        }

        if (estaColorOcupado(colorSeleccionado)) {
            mostrarError("El color seleccionado está ocupado.");
            actualizarSeleccion();
            return;
        }
        if (!CatalogoAvatares.esValido(avatarSeleccionado)) {
            mostrarError("Selecciona un avatar válido.");
            return;
        }
        if (estaAvatarOcupado(avatarSeleccionado)) {
            mostrarError("El avatar seleccionado está ocupado.");
            actualizarSeleccion();
            return;
        }
        solicitudPendiente = true;
        lblEstado.setForeground(Color.WHITE);
        lblEstado.setText("Guardando configuración...");
        actualizarSeleccion();
        try {
            controlador.solicitarConfigurarUsuario(colorSeleccionado, avatarSeleccionado);
        } catch (RuntimeException e) {
            solicitudPendiente = false;
            mostrarError("No se pudo enviar la configuración.");
            actualizarSeleccion();
        }
    }

    @Override
    public void actualizar(TipoActualizacionModelo tipo) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> actualizar(tipo));
            return;
        }
        if (!isDisplayable()) {
            return;
        }
        switch (tipo) {

            case USUARIO_CONFIGURADO -> {
                UsuarioConfiguradoDTO dto = modelo.getUltimoUsuarioConfigurado();
                if (dto != null
                        && dto.getJugador() != null
                        && Objects.equals(
                        dto.getJugador().getIdJugador(),
                        modelo.getIdJugadorLocal()
                ) && solicitudPendiente) {
                    solicitudPendiente = false;
                    JOptionPane.showMessageDialog(
                            this,
                            "Configuración guardada correctamente.",
                            "Configurar usuario",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    dispose();

                } else {
                    actualizarSeleccion();
                    actualizarJugadoresPreferencias();
                }
            }

            case CONFIGURACION_USUARIO_RECHAZADA -> {
                solicitudPendiente = false;
                mostrarError(modelo.getErrorConfiguracionUsuario());
                actualizarSeleccion();
            }

            case PREFERENCIAS_ACTUALIZADAS -> actualizarPreferenciasVisuales();

            case SALA_ACTUALIZADA -> {
                actualizarSeleccion();
                actualizarJugadoresPreferencias();
            }

            case PARTIDA_INICIADA -> dispose();

            case ESTADO_CONEXION -> {

                if (modelo.getEstadoConexion()
                        != EstadoConexion.EN_SALA) {

                    dispose();
                }
            }

            default -> {
                // Los eventos del juego no afectan esta vista.
            }
        }
    }

    private void mostrarError(String mensaje) {
        lblEstado.setForeground(new Color(248, 113, 113));
        lblEstado.setText(mensaje != null ? mensaje : "No se pudo guardar la configuración."
        );
    }

    private JLabel crearEtiqueta(String texto, int tamano) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setFont(new Font("Arial", Font.BOLD, tamano));

        return etiqueta;
    }

    private Color obtenerColorAWT(ColorJugador color) {
        if (color == null) {
            return Color.GRAY;
        }
        return switch (color) {

            case ROJO -> new Color(220, 38, 38);
            case AZUL -> new Color(37, 99, 235);
            case AMARILLO -> new Color(202, 138, 4);
            case VERDE -> new Color(22, 163, 74);
            case NARANJA -> new Color(249, 115, 22);
            case MENTA -> new Color(45, 190, 150);
            case MORADO -> new Color(147, 51, 234);
            case ROSA -> new Color(236, 72, 153);

            default -> Color.GRAY;
        };
    }

    private ImageIcon cargarAvatar(String avatar, int tamano) {
        if (avatar == null) {
            return null;
        }
        URL recurso = getClass().getResource("/avatares/" + avatar + ".png");
        if (recurso == null) {
            return null;
        }
        ImageIcon original = new ImageIcon(recurso);
        Image imagen = original.getImage().getScaledInstance(
                tamano,
                tamano,
                Image.SCALE_SMOOTH
        );
        return new ImageIcon(imagen);
    }

    private void colocarAvatar(JButton boton, String avatar, int tamano) {
        ImageIcon icono = cargarAvatar(avatar, tamano);
        boton.setIcon(icono);
        boton.setText(icono == null ? obtenerTextoAvatar(avatar) : "");
        boton.setToolTipText(avatar);
    }

    private String obtenerTextoAvatar(String avatar) {
        return avatar == null ? "?" : avatar.replace("avatar_", "Avatar ");
    }

    @Override
    public void dispose() {
        modelo.eliminarObserver(this);
        super.dispose();
    }
}