package Vista;

import Controlador.ControlPartida;
import Controlador.ControladorConfiguracionUsuario;
import Dominio.Avatar;
import Dominio.Jugador;
import Dominio.Partida;
import ENUM.ColorJugador;
import Modelo.IObserver;
import Modelo.ModeloConfiguracionUsuario;

import java.awt.*;
import java.net.URL;
import java.util.Map;
import java.util.Objects;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Vista correspondiente al caso de uso Configurar Usuario.
 *
 * Permite registrar el nombre, seleccionar un avatar y
 * personalizar los colores de los jugadores del tablero.
 *
 * Implementa Observer para actualizar la interfaz cuando
 * se producen cambios en el modelo.
 *
 * @author Equipo 2
 */
public class VistaConfiguracionUsuario extends JFrame implements IObserver {

    private final ControladorConfiguracionUsuario controlador;
    private final ModeloConfiguracionUsuario modelo;
    private JTextField txtNombre;
    private JButton btnRegistrarNombre;
    private JButton btnGuardar;
    private JButton btnLimpiar;
    private JLabel lblMensaje;
    private JPanel panelAvatares;
    private JPanel panelJugadores;
    private boolean actualizandoVista;
    private static final Color COLOR_SUPERIOR = new Color(72, 229, 154);
    private static final Color COLOR_INFERIOR = new Color(11, 56, 122);
    private static final Color COLOR_PANEL = new Color(0, 0, 0, 100);
    private static final Color COLOR_BOTON = new Color(11, 56, 122);
    private static final Color COLOR_SELECCION = Color.YELLOW;
    private static final Font FUENTE_TITULO = new Font("SansSerif", Font.BOLD, 42);
    private Runnable accionConfiguracionGuardada;

    /**
     * Constructor de la vista.
     *
     * @param controlador Controlador del caso de uso.
     * @param modelo Modelo de configuración del usuario.
     */
    public VistaConfiguracionUsuario(ControladorConfiguracionUsuario controlador, ModeloConfiguracionUsuario modelo) {

        this.controlador = Objects.requireNonNull(controlador);
        this.modelo = Objects.requireNonNull(modelo);
        inicializarComponentes();
        modelo.agregarObservador(this);
        controlador.iniciarConfiguracion();
        actualizarVistaCompleta();
    }

    /**
     * Inicializa los componentes gráficos de la ventana.
     */
    private void inicializarComponentes() {
        setTitle("Parchís - Equipo 2 | Configurar usuario");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1220, 780);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel panelPrincipal = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint degradado = new GradientPaint(0, 0, COLOR_SUPERIOR, 0, getHeight(), COLOR_INFERIOR);
                g2.setPaint(degradado);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(16, 60, 16, 60));
        setContentPane(panelPrincipal);
        panelPrincipal.add(crearEncabezado(), BorderLayout.NORTH);
        JPanel panelContenido = new JPanel();
        panelContenido.setOpaque(false);
        panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
        panelContenido.add(crearPanelNombre());
        panelContenido.add(Box.createVerticalStrut(12));
        panelContenido.add(crearTituloSeccion("Selecciona tu avatar"));
        panelContenido.add(Box.createVerticalStrut(10));
        panelAvatares = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        panelAvatares.setOpaque(false);
        panelContenido.add(panelAvatares);
        panelContenido.add(Box.createVerticalStrut(12));
        panelContenido.add(crearTituloSeccion("Personaliza los colores de tu tablero"));
        panelContenido.add(Box.createVerticalStrut(10));
        panelJugadores = new JPanel();
        panelJugadores.setOpaque(false);
        panelContenido.add(panelJugadores);
        panelContenido.add(Box.createVerticalStrut(15));
        JLabel lblPrivacidad = new JLabel("Los colores seleccionados únicamente afectan tu vista del tablero.");
        lblPrivacidad.setForeground(Color.WHITE);
        lblPrivacidad.setAlignmentX(Component.CENTER_ALIGNMENT);
        panelContenido.add(lblPrivacidad);
        JScrollPane scroll = new JScrollPane(panelContenido);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        panelPrincipal.add(scroll, BorderLayout.CENTER);
        panelPrincipal.add(crearPanelInferior(), BorderLayout.SOUTH);
    }

    /**
     * Establece la acción que se ejecutará después de guardar correctamente la
     * configuración.
     *
     * @param accion Acción de navegación.
     */
    public void setAccionConfiguracionGuardada(Runnable accion) {
        this.accionConfiguracionGuardada = accion;
    }
    
    /**
     * Crea el encabezado de la ventana.
     *
     * @return Panel del encabezado.
     */
    private JPanel crearEncabezado() {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setOpaque(false);
        JLabel titulo = new JLabel("PARCHÍS", SwingConstants.CENTER);
        titulo.setFont(FUENTE_TITULO);
        titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("CONFIGURACIÓN DE USUARIO", SwingConstants.CENTER);
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        subtitulo.setForeground(Color.WHITE);
        panel.add(titulo);
        panel.add(subtitulo);
        return panel;
    }

    /**
     * Crea el panel para registrar el nombre del jugador.
     *
     * @return Panel de registro.
     */
    private JPanel crearPanelNombre() {
        JPanel panel = new PanelRedondeado(COLOR_PANEL, false);
        panel.setLayout(new BorderLayout(15, 5));
        panel.setBorder(new EmptyBorder(8, 15, 8, 15));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
        panel.setPreferredSize(new Dimension(900, 54));
        JLabel lblNombre = new JLabel("Nombre del jugador:");
        lblNombre.setForeground(Color.WHITE);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 15));
        txtNombre = new JTextField();
        txtNombre.setFont(new Font("SansSerif", Font.PLAIN, 16));
        btnRegistrarNombre = crearBoton("Registrar nombre");
        btnRegistrarNombre.addActionListener(e ->controlador.registrarNombreJugador(txtNombre.getText()));
        txtNombre.addActionListener(e ->controlador.registrarNombreJugador(txtNombre.getText()));

        panel.add(lblNombre, BorderLayout.WEST);
        panel.add(txtNombre, BorderLayout.CENTER);
        panel.add(btnRegistrarNombre, BorderLayout.EAST);
        return panel;
    }

    /**
     * Crea el panel inferior con los botones y mensajes.
     *
     * @return Panel inferior.
     */
    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);
        lblMensaje = new JLabel("Registra tu nombre para continuar.",SwingConstants.CENTER);
        lblMensaje.setForeground(Color.WHITE);
        lblMensaje.setOpaque(true);
        lblMensaje.setBackground(new Color(7, 30, 58));
        lblMensaje.setBorder(new EmptyBorder(8, 10, 8, 10));
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        panelBotones.setOpaque(false);
        btnGuardar = crearBoton("Guardar cambios");
        btnGuardar.setPreferredSize(new Dimension(190, 40));
        btnGuardar.addActionListener(e ->controlador.guardarConfiguracion());
        btnLimpiar = crearBoton("Limpiar selección");
        btnLimpiar.setPreferredSize( new Dimension(170, 40));
        btnLimpiar.addActionListener(e ->controlador.limpiarConfiguracion());
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnGuardar);
        panel.add(lblMensaje, BorderLayout.NORTH);
        panel.add(panelBotones, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Muestra los avatares disponibles en el modelo.
     */
    private void mostrarAvatares() {

        panelAvatares.removeAll();
        int cantidad = modelo.getAvataresDisponibles().size() + 1;
        panelAvatares.setLayout(new GridLayout(0, Math.min(cantidad, 9), 8, 6));
        panelAvatares.setMaximumSize(new Dimension(1050, ((cantidad + 8) / 9) * 92));

        Integer idSeleccionado =
                modelo.getIdAvatarSeleccionado();

        JButton btnAutomatico = crearBoton("Automático");

        btnAutomatico.setPreferredSize(
                new Dimension(105, 86));

        btnAutomatico.setEnabled(puedeEditar());

        if (idSeleccionado == null) {

            btnAutomatico.setBorder(BorderFactory.createLineBorder(COLOR_SELECCION, 3));
        }
        btnAutomatico.addActionListener(e -> controlador.seleccionarAvatar(null));
        panelAvatares.add(btnAutomatico);
        for (Avatar avatar : modelo.getAvataresDisponibles()) {
            JButton boton = crearBoton("");
            boton.setPreferredSize(new Dimension(90, 86));
            boton.setBackground(new Color(25, 85, 110));
            boton.setForeground(Color.WHITE);
            boton.setFocusPainted(false);
            boton.setText("Avatar " + avatar.getIdAvatar());
            boton.setHorizontalTextPosition(SwingConstants.CENTER);
            boton.setVerticalTextPosition(SwingConstants.BOTTOM);
            ImageIcon imagen = cargarImagen(avatar.getImagen(), 60, 60);
            if (imagen != null) {
                boton.setIcon(imagen);
            } else {
                boton.setIcon(crearSprite(avatar.getImagen(), 52));
            }
            if (Objects.equals(idSeleccionado, avatar.getIdAvatar())) {
                boton.setBorder(BorderFactory.createLineBorder(COLOR_SELECCION, 3));
            } else {
                boton.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 1));
            }
            boton.setEnabled(puedeEditar());
            boton.addActionListener(e -> {
                if (!actualizandoVista) {
                    controlador.seleccionarAvatar(avatar.getIdAvatar());
                }
            });
            panelAvatares.add(boton);
        }
        panelAvatares.revalidate();
        panelAvatares.repaint();
    }

    /**
     * Muestra los jugadores y sus selectores de colores.
     */
    private void mostrarJugadores() {
        panelJugadores.removeAll();
        int cantidad = modelo.getJugadores().size();
        if (cantidad == 0) {
            panelJugadores.revalidate();
            panelJugadores.repaint();
            return;
        }
        panelJugadores.setLayout(new GridLayout(0, Math.min(cantidad, 4), 15, 15));
        for (Jugador jugador : modelo.getJugadores()) {
            panelJugadores.add(crearTarjetaJugador(jugador));
        }
        panelJugadores.revalidate();
        panelJugadores.repaint();
    }

    /**
     * Crea una tarjeta con la información del jugador
     * y su selector de color.
     *
     * @param jugador Jugador objetivo.
     * @return Tarjeta del jugador.
     */
    private JPanel crearTarjetaJugador(Jugador jugador) {
        Long idJugador = jugador.getIdJugador();
        boolean jugadorLocal = Objects.equals(idJugador, modelo.getIdJugador());
        JPanel tarjeta = new PanelRedondeado(
                jugadorLocal ? new Color(255, 255, 255, 90) : COLOR_PANEL,
                jugadorLocal);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(new EmptyBorder(15, 10, 15, 10));
        tarjeta.setPreferredSize(new Dimension(190, 190));
        String nombre = jugador.getNombre();
        if (nombre == null || nombre.isBlank()) {
            nombre = "Jugador " + idJugador;
        }
        if (jugadorLocal) {
            nombre += " (Tú)";
        }
        JLabel lblNombre = new JLabel(nombre);
        lblNombre.setForeground(Color.WHITE);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblNombre.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblAvatar = new JLabel();
        lblAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblAvatar.setPreferredSize(new Dimension(65, 65));
        String rutaAvatar = jugador.getAvatar();
        if (jugadorLocal&& modelo.getAvatarSeleccionado() != null) {
            rutaAvatar = modelo.getAvatarSeleccionado().getImagen();
        }
        ImageIcon imagen = cargarImagen(rutaAvatar, 65, 65);
        if (imagen != null) {
            lblAvatar.setIcon(imagen);
        } else {
            lblAvatar.setIcon(crearSprite(rutaAvatar, 65));
        }
        JComboBox<ColorJugador> cmbColores = new JComboBox<>();
        cmbColores.setMaximumSize(new Dimension(170, 30));
        cmbColores.setAlignmentX(Component.CENTER_ALIGNMENT);
        cmbColores.addItem(null);
        for (ColorJugador color : modelo.obtenerColoresParaJugador(idJugador)) {
            cmbColores.addItem(color);
        }
        cmbColores.setRenderer(new RenderizadorColor());
        Map<Long, ColorJugador> preferencias = modelo.getPreferenciasColor();
        ColorJugador colorSeleccionado = preferencias.get(idJugador);
        cmbColores.setSelectedItem(colorSeleccionado);
        cmbColores.setEnabled(puedeEditar());
        cmbColores.addActionListener(e -> {
            if (!actualizandoVista) {
                ColorJugador color =(ColorJugador) cmbColores.getSelectedItem();
                controlador.asignarColor(idJugador, color);
            }
        });
        JPanel ficha = crearVistaPreviaFicha(colorSeleccionado);
        ficha.setAlignmentX(Component.CENTER_ALIGNMENT);
        tarjeta.add(lblAvatar);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(lblNombre);
        tarjeta.add(Box.createVerticalStrut(10));
        tarjeta.add(cmbColores);
        tarjeta.add(Box.createVerticalStrut(10));
        tarjeta.add(ficha);
        return tarjeta;
    }

    /**
     * Crea una representación gráfica de una ficha.
     *
     * @param color Color seleccionado.
     * @return Panel que representa la ficha.
     */
    private JPanel crearVistaPreviaFicha(ColorJugador color) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int diametro = 30;
                int x = (getWidth() - diametro) / 2;
                int y = (getHeight() - diametro) / 2;
                g2.setColor(convertirColor(color));
                g2.fillOval(x, y, diametro, diametro);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(x + 4, y + 4, diametro - 8, diametro - 8);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(1));
                g2.drawOval(x, y, diametro, diametro);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(45, 45));
        panel.setMaximumSize(new Dimension(45, 45));
        return panel;
    }
    
    /**
     * Permite mostrar el nombre y una muestra visual
     * del color dentro del JComboBox.
     */
    private class RenderizadorColor extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel etiqueta = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            ColorJugador color = (ColorJugador) value;
            if (color == null) {
                etiqueta.setText("Automático");
            } else {
                etiqueta.setText(color.name());
            }
            etiqueta.setIcon(new Icon() {
                @Override
                public int getIconWidth() {
                    return 18;
                }
                @Override
                public int getIconHeight() {
                    return 18;
                }
                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    g.setColor(convertirColor(color));
                    g.fillRoundRect(x, y, 16, 16, 4, 4);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRoundRect(x, y, 16, 16, 4, 4);
                }
            });
            return etiqueta;
        }
    }

    /**
     * Recibe las notificaciones del modelo.
     *
     * @param evento Evento que indica el cambio producido.
     */
    @Override
    public void actualizar(String evento) {
        Runnable tarea = () -> procesarActualizacion(evento);
        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
        } else {
            SwingUtilities.invokeLater(tarea);
        }
    }

    /**
     * Procesa las notificaciones recibidas del modelo.
     *
     * @param evento Tipo de cambio producido.
     */
    private void procesarActualizacion(String evento) {
        switch (evento) {
            case "NOMBRE_REGISTRADO":
                txtNombre.setText(modelo.getNombreUsuario());
                actualizarVistaCompleta();
                mostrarMensaje("Nombre registrado correctamente.");
                break;
            case "JUGADORES_ACTUALIZADOS":
            case "AVATARES_DISPONIBLES":
            case "AVATAR_SELECCIONADO":
            case "COLORES_DISPONIBLES":
            case "COLOR_ASIGNADO":
            case "PREFERENCIA_ELIMINADA":
            case "PREFERENCIAS_ACTUALIZADAS":
                actualizarVistaCompleta();
                break;
            case "CONFIGURACION_GUARDADA":
                actualizarVistaCompleta();
                mostrarConfiguracionGuardada();
                break;
            case "CONFIGURACION_LIMPIADA":
                actualizarVistaCompleta();
                mostrarMensaje("Se limpiaron las selecciones.");
                break;
            case "ESTADO_CONFIGURACION":
                actualizarVistaCompleta();
                if (!modelo.isConfiguracionPermitida()) {
                    mostrarMensaje("La partida ya no permite cambios.");
                }
                break;
            case "ERROR_CONFIGURACION":
                actualizarVistaCompleta();
                mostrarError(modelo.getMensaje());
                break;
            default:
                actualizarVistaCompleta();
                break;
        }
    }

    /**
     * Actualiza los componentes gráficos utilizando
     * los datos almacenados en el modelo.
     */
    private void actualizarVistaCompleta() {
        actualizandoVista = true;
        try {
            if (modelo.isNombreRegistrado()) {
                txtNombre.setText(modelo.getNombreUsuario());
            }
            mostrarAvatares();
            mostrarJugadores();
            actualizarControles();
        } finally {
            actualizandoVista = false;
        }
    }

    /**
     * Verifica si el jugador puede modificar su
     * configuración visual.
     *
     * @return true si puede editar.
     */
    private boolean puedeEditar() {
        return modelo.isNombreRegistrado() && modelo.isConfiguracionPermitida();
    }

    /**
     * Habilita o deshabilita los controles dependiendo
     * del estado actual del modelo.
     */
    private void actualizarControles() {
        boolean nombreEditable = modelo.isConfiguracionPermitida() && !modelo.isNombreRegistrado();
        txtNombre.setEnabled(nombreEditable);
        btnRegistrarNombre.setEnabled(nombreEditable);
        btnGuardar.setEnabled(puedeEditar());
        btnLimpiar.setEnabled(puedeEditar());
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param mensaje Mensaje que se desea mostrar.
     */
    private void mostrarMensaje(String mensaje) {
        lblMensaje.setForeground(Color.WHITE);
        lblMensaje.setText(mensaje);
    }

    /**
     * Muestra un mensaje de error.
     *
     * @param mensaje Descripción del error.
     */
    private void mostrarError(String mensaje) {
        lblMensaje.setForeground(new Color(255, 180, 180));
        lblMensaje.setText(mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Error de configuración", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Informa al usuario que su configuración fue guardada y ejecuta la acción
     * de navegación correspondiente.
     */
    private void mostrarConfiguracionGuardada() {
        mostrarMensaje(modelo.getMensaje());
        JOptionPane.showMessageDialog(this, "Tu configuración se guardó correctamente.", "Configuración guardada", JOptionPane.INFORMATION_MESSAGE
        );
        if (accionConfiguracionGuardada != null) {
            accionConfiguracionGuardada.run();
            dispose();
        }
    }

    /**
     * Crea un botón con el estilo de la aplicación.
     *
     * @param texto Texto del botón.
     * @return Botón configurado.
     */
    private JButton crearBoton(String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(COLOR_BOTON);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("SansSerif", Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setBorderPainted(true);
        boton.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 100), 1));
        boton.setOpaque(true);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    /**
     * Crea el título de una sección.
     *
     * @param texto Texto del título.
     * @return Etiqueta configurada.
     */
    private JLabel crearTituloSeccion(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 20));
        etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
        return etiqueta;
    }

    /**
     * Convierte un ColorJugador a un color de Java AWT.
     *
     * @param color Color del dominio.
     * @return Color utilizado por la interfaz.
     */
    private Color convertirColor(ColorJugador color) {
        if (color == null) {
            return Color.GRAY;
        }
        return switch (color) {
            case ROJO -> new Color(192, 18, 18);
            case NARANJA -> new Color(255, 128, 0);
            case AMARILLO -> new Color(214, 206, 0);
            case VERDE -> new Color(78, 138, 36);
            case MENTA -> new Color(0, 230, 170);
            case AZUL -> new Color(46, 98, 179);
            case MORADO -> new Color(128, 0, 255);
            case ROSA -> new Color(255, 38, 146);
        };
    }

    /**
     * Carga una imagen desde los recursos del proyecto
     * o desde una ruta de archivo.
     *
     * @param ruta Ruta de la imagen.
     * @param ancho Ancho deseado.
     * @param alto Alto deseado.
     * @return Imagen escalada o null si no existe.
     */
    private ImageIcon cargarImagen(String ruta, int ancho, int alto) {
        if (ruta == null || ruta.isBlank()) {
            return null;
        }
        String rutaRecurso = ruta.startsWith("/") ? ruta : "/" + ruta;
        URL recurso = getClass().getResource(rutaRecurso);
        ImageIcon imagen;
        if (recurso != null) {
            imagen = new ImageIcon(recurso);
        } else {
            imagen = new ImageIcon(ruta);
        }
        if (imagen.getIconWidth() <= 0) {
            return null;
        }
        Image escalada = imagen.getImage().getScaledInstance(ancho, alto, Image.SCALE_FAST);
        return new ImageIcon(escalada);
    }

    /**
     * Muestra la ventana de configuración.
     */
    public void mostrarConfiguracion() {
        setVisible(true);
    }

    /**
     * Elimina la suscripción al modelo cuando
     * se cierra la ventana.
     */
    @Override
    public void dispose() {
        modelo.eliminarObservador(this);
        super.dispose();
    }

    /** Panel con fondo redondeado y resaltado opcional. */
    private class PanelRedondeado extends JPanel {
        private final Color fondo;
        private final boolean seleccionado;

        PanelRedondeado(Color fondo, boolean seleccionado) {
            this.fondo = fondo;
            this.seleccionado = seleccionado;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);
            if (seleccionado) {
                g2.setColor(COLOR_SELECCION);
                g2.setStroke(new BasicStroke(3));
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 20, 20);
            }
            g2.dispose();
        }
    }

    /** Dibuja un avatar de respaldo si no existe su archivo de imagen. */
    private Icon crearSprite(String ruta, int tam) {
        Color[] colores = {Color.ORANGE, new Color(186, 45, 212),
            Color.GREEN, new Color(255, 38, 146), new Color(255, 128, 0),
            new Color(0, 230, 170), new Color(46, 98, 179), Color.WHITE};
        Color color = Color.GRAY;
        if (ruta != null && !ruta.isBlank()) {
            String archivo = ruta.replace('\\', '/');
            archivo = archivo.substring(archivo.lastIndexOf('/') + 1);
            java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("avatar(\\d+)", java.util.regex.Pattern.CASE_INSENSITIVE)
                    .matcher(archivo);
            int indice = Math.floorMod(archivo.hashCode(), colores.length);
            if (m.find()) {
                try { indice = Math.floorMod(Integer.parseInt(m.group(1)) - 1, colores.length); }
                catch (NumberFormatException ignored) { }
            }
            color = colores[indice];
        }
        final Color relleno = color;
        return new Icon() {
            public int getIconWidth() { return tam; }
            public int getIconHeight() { return tam; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.translate(x, y);
                g2.scale(tam / 60.0, tam / 60.0);
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.BLACK);
                g2.fillRoundRect(0, 2, 60, 55, 12, 12);
                g2.setColor(relleno);
                g2.fillRoundRect(4, 6, 52, 47, 8, 8);
                g2.setColor(Color.BLACK);
                g2.fillRect(15, 20, 8, 8);
                g2.fillRect(37, 20, 8, 8);
                g2.dispose();
            }
        };
    }
}
