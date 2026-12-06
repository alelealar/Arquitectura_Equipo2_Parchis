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

    private final Map<String, JButton> botonesAvatares =
            new HashMap<>();

    private final Map<ColorJugador, JButton> botonesColores =
            new EnumMap<>(ColorJugador.class);

    public VistaConfiguracionUsuario(
            JFrame propietario,
            IControlConfigurarUsuario controlador,
            IModeloCliente modelo) {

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

        colorSeleccionado = jugador.getColor();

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
        principal.setLayout(
                new BoxLayout(principal, BoxLayout.Y_AXIS)
        );

        principal.setBackground(fondo);
        principal.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel titulo = crearEtiqueta(
                "CONFIGURAR USUARIO", 24
        );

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

        setContentPane(principal);
        setSize(560, 650);
        setLocationRelativeTo(getOwner());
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

                avatarSeleccionado = avatar;
                actualizarSeleccion();
            });

            botonesAvatares.put(avatar, boton);
            panel.add(boton);
        }

        return panel;
    }

    private JPanel crearPanelColores() {

        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setOpaque(false);

        for (ColorJugador color :
                CatalogoColores.obtenerColoresTablero()) {

            JButton boton = new JButton();

            boton.setPreferredSize(new Dimension(100, 65));
            boton.setBackground(obtenerColorAWT(color));
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);

            boton.setFont(new Font("Arial", Font.BOLD, 12));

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
                        )
                                && jugador.getColor() == color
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
                        && colorSeleccionado != null
                        && !estaColorOcupado(colorSeleccionado)
                        && CatalogoAvatares.esValido(
                        avatarSeleccionado
                )
        );
    }

    private void actualizarAvatares() {

        botonesAvatares.forEach((avatar, boton) -> {

            boolean seleccionado =
                    Objects.equals(avatar, avatarSeleccionado);

            boton.setBorder(
                    BorderFactory.createLineBorder(
                            seleccionado
                                    ? new Color(96, 165, 250)
                                    : new Color(71, 85, 105),
                            seleccionado ? 3 : 1
                    )
            );

            boton.setEnabled(!solicitudPendiente);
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
        if (solicitudPendiente) {
            return;
        }
        if (modelo.getEstadoConexion() != EstadoConexion.EN_SALA) {
            mostrarError("La sala ya no está disponible.");
            return;
        }
        if (estaColorOcupado(colorSeleccionado)) {
            mostrarError("El color seleccionado está ocupado.");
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
                }
            }

            case CONFIGURACION_USUARIO_RECHAZADA -> {
                solicitudPendiente = false;
                mostrarError(modelo.getErrorConfiguracionUsuario());
                actualizarSeleccion();
            }

            case SALA_ACTUALIZADA -> actualizarSeleccion();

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