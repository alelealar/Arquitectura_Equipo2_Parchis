package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlConexion;
import com.eq2.parchis.cliente.control.IControlPartida;
import com.eq2.parchis.cliente.control.IControlConfigurarUsuario;
import com.eq2.parchis.cliente.modelo.EstadoConexion;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.IObservador;
import com.eq2.parchis.cliente.modelo.SolicitudEntrante;
import com.eq2.parchis.comunes.catalogos.CatalogoAvatares;
import com.eq2.parchis.comunes.dtos.*;
import com.eq2.parchis.comunes.enums.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.net.URL;
import java.util.*;
import java.util.List;
import javax.swing.Timer;

public class VistaJuego extends JFrame implements IObservador {
    private static final int MIN_JUGADORES = 2;
    private static final int MAX_JUGADORES = 4;

    private final IModeloCliente modelo;
    private final IControlPartida controlador;
    private IControlConexion controlConexion;

    private final JLabel lblTurno = new JLabel();
    private final JLabel lblMensaje = new JLabel();
    private PanelTablero panelTablero;

    private final JPanel panelSolicitud = new JPanel();
    private final JLabel lblSolicitudTexto = new JLabel("", SwingConstants.CENTER);
    private final JButton btnAceptarSolicitud = new JButton("Aceptar");
    private final JButton btnRechazarSolicitud = new JButton("Rechazar");

    private final Map<Long, Point> posicionesFichasPantalla = new HashMap<>();
    private final Map<ColorJugador, Color> paletaVisual = new HashMap<>();
    private final List<JugadorDTO> ordenLlegada = new ArrayList<>();
    private final Set<Long> jugadoresListosLocalmente = new HashSet<>();
    private Rectangle boundsDado;
    private Rectangle boundsBotonListo;
    private boolean mostrarSeleccionFichas;
    private boolean solicitudPendiente;
    private int segundosCuentaRegresiva;
    private Timer timerCuentaRegresiva;
    private final Map<String, ImageIcon> imagenesAvatares = new HashMap<>();

    private IControlConfigurarUsuario controlConfigurarUsuario;
    private VistaConfiguracionUsuario vistaConfiguracionUsuario;
    private Rectangle boundsAvatarLocal;

    public VistaJuego(IControlPartida controlador, IModeloCliente modelo) {
        this(controlador, modelo, null);
    }

    public VistaJuego(IControlPartida controlador, IModeloCliente modelo, IControlConexion controlConexion) {
        this.controlador = Objects.requireNonNull(controlador);
        this.modelo = Objects.requireNonNull(modelo);
        this.controlConexion = controlConexion;
        inicializarPaletaPorDefecto();
        configurarVentana();
        modelo.agregarObserver(this);
        actualizar(TipoActualizacionModelo.SALA_ACTUALIZADA);
    }

    public void setControlConexion(IControlConexion controlConexion) {
        if (controlConexion != null) {
            this.controlConexion = controlConexion;
        }
        refrescarPanelSolicitud();
    }

    private void inicializarPaletaPorDefecto() {
        paletaVisual.put(ColorJugador.ROJO, new Color(192, 18, 18));
        paletaVisual.put(ColorJugador.AZUL, new Color(46, 98, 179));
        paletaVisual.put(ColorJugador.AMARILLO, new Color(214, 206, 0));
        paletaVisual.put(ColorJugador.VERDE, new Color(78, 138, 36));
        paletaVisual.put(ColorJugador.NARANJA, new Color(249, 115, 22));
        paletaVisual.put(ColorJugador.MENTA, new Color(45, 190, 150));
        paletaVisual.put(ColorJugador.MORADO, new Color(147, 51, 234));
        paletaVisual.put(ColorJugador.ROSA, new Color(236, 72, 153));
    }

    public void cambiarColorVisualJugador(ColorJugador colorLogico, Color nuevoColorVisual) {
        if (colorLogico != null && nuevoColorVisual != null) {
            paletaVisual.put(colorLogico, nuevoColorVisual);
            if (panelTablero != null) {
                panelTablero.repaint();
            }
        }
    }

    private void configurarVentana() {
        setTitle("Parchís - Equipo 2");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        panelTablero = new PanelTablero();
        panelTablero.setPreferredSize(new Dimension(1220, 750));
        setContentPane(panelTablero);
        pack();
        setLocationRelativeTo(null);
    }

    private void inicializarPanelSolicitud() {
        panelSolicitud.setLayout(null);
        panelSolicitud.setBackground(new Color(98, 0, 179));
        panelSolicitud.setBorder(BorderFactory.createLineBorder(new Color(45, 0, 95), 2, true));
        panelSolicitud.setSize(480, 190);
        panelSolicitud.setVisible(false);

        lblSolicitudTexto.setBounds(20, 32, 440, 44);
        lblSolicitudTexto.setForeground(Color.WHITE);
        lblSolicitudTexto.setFont(new Font("SansSerif", Font.PLAIN, 22));

        btnAceptarSolicitud.setBounds(95, 112, 130, 38);
        btnAceptarSolicitud.setBackground(new Color(18, 155, 35));
        btnAceptarSolicitud.setForeground(Color.WHITE);
        btnAceptarSolicitud.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnAceptarSolicitud.setFocusPainted(false);

        btnRechazarSolicitud.setBounds(255, 112, 130, 38);
        btnRechazarSolicitud.setBackground(new Color(145, 0, 0));
        btnRechazarSolicitud.setForeground(Color.WHITE);
        btnRechazarSolicitud.setFont(new Font("SansSerif", Font.BOLD, 15));
        btnRechazarSolicitud.setFocusPainted(false);

        btnAceptarSolicitud.addActionListener(e -> responderSolicitudActual(true));
        btnRechazarSolicitud.addActionListener(e -> responderSolicitudActual(false));

        panelSolicitud.add(lblSolicitudTexto);
        panelSolicitud.add(btnAceptarSolicitud);
        panelSolicitud.add(btnRechazarSolicitud);
    }

    private int cantidadJugadoresConectados() {
        List<JugadorDTO> actuales = modelo.getJugadores();
        return actuales == null ? 0 : actuales.size();
    }

    private boolean tieneMinimoJugadores() {
        return cantidadJugadoresConectados() >= MIN_JUGADORES;
    }

    private boolean debeMostrarBotonListo() {
        int total = cantidadJugadoresConectados();
        return modelo.getEstadoConexion() != EstadoConexion.EN_PARTIDA
                && total >= MIN_JUGADORES
                && total < MAX_JUGADORES
                && modelo.getIdJugadorLocal() != null;
    }

    private void alternarListoJugadorLocal() {
        Long idLocal = modelo.getIdJugadorLocal();
        if (idLocal == null || !tieneMinimoJugadores()) {
            return;
        }
        boolean estabaListo = jugadoresListosLocalmente.contains(idLocal);
        if (estabaListo) {
            jugadoresListosLocalmente.remove(idLocal);
        } else {
            jugadoresListosLocalmente.add(idLocal);
        }
        if (!estabaListo && controlConexion != null && modelo.esAnfitrion()) {
            controlConexion.iniciarPartida();
        }
        if (panelTablero != null) {
            panelTablero.repaint();
        }
    }

    private void iniciarCuentaRegresiva() {
        if (!tieneMinimoJugadores()) {
            segundosCuentaRegresiva = 0;
            return;
        }
        if (timerCuentaRegresiva != null && timerCuentaRegresiva.isRunning()) {
            timerCuentaRegresiva.stop();
        }
        segundosCuentaRegresiva = 3;
        if (panelTablero != null) {
            panelTablero.repaint();
        }

        timerCuentaRegresiva = new Timer(1000, e -> {
            segundosCuentaRegresiva--;
            if (segundosCuentaRegresiva <= 0) {
                segundosCuentaRegresiva = 0;
                timerCuentaRegresiva.stop();
                JugadorDTO activo = obtenerJugadorActual();
                if (activo != null && activo.getNombre() != null) {
                    lblMensaje.setText("¡Comienza el juego! Turno de " + activo.getNombre());
                }
            }
            if (panelTablero != null) {
                panelTablero.repaint();
            }
        });
        timerCuentaRegresiva.start();
    }

    private void responderSolicitudActual(boolean aceptada) {
        List<SolicitudEntrante> solicitudes = modelo.getSolicitudesEntrantes();
        if (solicitudes == null || solicitudes.isEmpty()) {
            refrescarPanelSolicitud();
            return;
        }
        SolicitudEntrante actual = solicitudes.get(0);
        if (actual == null) {
            refrescarPanelSolicitud();
            return;
        }
        if (controlConexion == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se ha asignado IControlConexion a VistaJuego.",
                    "Error de conexión",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        btnAceptarSolicitud.setEnabled(false);
        btnRechazarSolicitud.setEnabled(false);
        try {
            controlConexion.responderSolicitud(actual.getIdSolicitud(), aceptada);
        } finally {
            btnAceptarSolicitud.setEnabled(true);
            btnRechazarSolicitud.setEnabled(true);
            refrescarPanelSolicitud();
        }
    }

    private void refrescarPanelSolicitud() {
        if (panelTablero == null) {
            return;
        }
        List<SolicitudEntrante> solicitudes = modelo.getSolicitudesEntrantes();
        if (solicitudes == null || solicitudes.isEmpty()) {
            panelSolicitud.setVisible(false);
            return;
        }
        SolicitudEntrante actual = solicitudes.get(0);
        String nombre = (actual != null && actual.getNombreJugador() != null && !actual.getNombreJugador().isBlank())
                ? actual.getNombreJugador()
                : "Jugador";
        lblSolicitudTexto.setText("<html><center>El jugador <b>" + nombre + "</b> desea unirse</center></html>");

        int w = panelTablero.getWidth() > 0 ? panelTablero.getWidth() : 1220;
        int h = panelTablero.getHeight() > 0 ? panelTablero.getHeight() : 750;
        panelSolicitud.setLocation((w - panelSolicitud.getWidth()) / 2, (h - panelSolicitud.getHeight()) / 2);
        panelSolicitud.setVisible(true);
        panelTablero.setComponentZOrder(panelSolicitud, 0);
        panelTablero.repaint();
    }

    @Override
    public void setVisible(boolean b) {
        if (b) {
            for (Frame frame : Frame.getFrames()) {
                if (frame != this && frame.isDisplayable() && frame.isVisible()) {
                    frame.setVisible(false);
                }
            }
        }
        super.setVisible(b);
    }

    @Override
    public void dispose() {
        if (vistaConfiguracionUsuario != null) {
            vistaConfiguracionUsuario.dispose();
            vistaConfiguracionUsuario = null;
        }
        modelo.eliminarObserver(this);
        if (timerCuentaRegresiva != null) {
            timerCuentaRegresiva.stop();
        }
        if (panelTablero != null) {
            panelTablero.timerAnimacion.stop();
        }
        super.dispose();
    }

    private void sincronizarOrdenLlegada() {
        List<JugadorDTO> actuales = modelo.getJugadores();
        if (actuales == null) {
            return;
        }
        Set<Long> idsPresentes = new HashSet<>();
        for (JugadorDTO j : actuales) {
            if (j != null && j.getIdJugador() != null) {
                idsPresentes.add(j.getIdJugador());
            }
        }
        ordenLlegada.removeIf(j -> j == null || j.getIdJugador() == null || !idsPresentes.contains(j.getIdJugador()));
        jugadoresListosLocalmente.retainAll(idsPresentes);

        for (JugadorDTO j : actuales) {
            if (j == null || j.getIdJugador() == null) {
                continue;
            }
            boolean existe = false;
            for (int i = 0; i < ordenLlegada.size(); i++) {
                if (Objects.equals(ordenLlegada.get(i).getIdJugador(), j.getIdJugador())) {
                    ordenLlegada.set(i, j);
                    existe = true;
                    break;
                }
            }
            if (!existe && ordenLlegada.size() < MAX_JUGADORES) {
                ordenLlegada.add(j);
            }
        }
    }

    private Point obtenerPosicionPorColor(ColorJugador color, int w, int h) {
        if (color == null) {
            return new Point(135, 110);
        }
        switch (color) {
            case AMARILLO:
                return new Point(135, 110);
            case AZUL:
                return new Point(w - 215, 110);
            case VERDE:
                return new Point(135, h - 220);
            case ROJO:
                return new Point(w - 215, h - 220);
            default:
                return new Point(135, 110);
        }
    }

    private JugadorDTO obtenerJugadorActual() {
        return modelo.getJugadores().stream()
                .filter(j -> Objects.equals(j.getIdJugador(), modelo.getIdJugadorActual()))
                .findFirst().orElse(null);
    }

    private boolean puedeTirar() {
        return segundosCuentaRegresiva <= 0
                && tieneMinimoJugadores()
                && !solicitudPendiente
                && !modelo.isPartidaFinalizada()
                && modelo.getEstadoConexion() == EstadoConexion.EN_PARTIDA
                && modelo.getIdJugadorLocal() != null
                && modelo.esMiTurno()
                && modelo.getFichasMovibles().isEmpty();
    }

    @Override
    public void actualizar(TipoActualizacionModelo tipo) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> actualizar(tipo));
            return;
        }
        sincronizarOrdenLlegada();
        refrescarPanelSolicitud();

        JugadorDTO activo = obtenerJugadorActual();
        lblTurno.setText("Turno: " + (activo == null ? "-" : activo.getNombre()));

        if (!tieneMinimoJugadores()) {
            segundosCuentaRegresiva = 0;
            if (timerCuentaRegresiva != null) {
                timerCuentaRegresiva.stop();
            }
            lblMensaje.setText("Se requieren mínimo 2 jugadores para iniciar.");
        } else if (tipo != null) {
            switch (tipo) {
                case SALA_ACTUALIZADA -> {
                    int total = cantidadJugadoresConectados();
                    lblMensaje.setText(total < MAX_JUGADORES
                            ? "Jugadores: " + total + "/" + MAX_JUGADORES + ". Marca Listo para iniciar."
                            : "Sala completa (4/4). Iniciando partida...");
                }
                case PARTIDA_INICIADA -> {
                    lblMensaje.setText("Orden asignado. Iniciando partida...");
                    iniciarCuentaRegresiva();
                }
                case TURNO_CAMBIADO -> lblMensaje.setText(modelo.esMiTurno() ? "Lanza el dado." : "Esperando al jugador en turno.");
                case DADO_LANZADO -> lblMensaje.setText("Dado: " + modelo.getResultadoDado() + (modelo.getFichasMovibles().isEmpty() ? ". Sin fichas disponibles." : ". Selecciona una ficha."));
                case FICHA_INCORPORADA -> lblMensaje.setText(modelo.getUltimaIncorporacion() != null && modelo.getUltimaIncorporacion().huboCaptura() ? "¡Captura en la salida!" : "Ficha incorporada.");
                case FICHA_MOVIDA -> {
                    var m = modelo.getUltimoMovimiento();
                    lblMensaje.setText(m == null ? "Ficha movida." : m.isBonoPendiente() ? "Bono de " + m.getValorBono() + " casillas." : m.isBonoPerdido() ? "Bono perdido." : m.isHuboCaptura() ? "¡Captura!" : "Ficha movida.");
                }
                case PENALIZACION -> lblMensaje.setText("¡Penalización por tres seises!");
                case LANZAMIENTO_RECHAZADO, MOVIMIENTO_RECHAZADO, INCORPORACION_RECHAZADA -> lblMensaje.setText(modelo.getUltimoError());
                case USUARIO_CONFIGURADO, PREFERENCIAS_ACTUALIZADAS -> {
                    panelTablero.repaint();
                    return;
                }

                case PARTIDA_FINALIZADA -> lblMensaje.setText("¡Partida finalizada!");
                default -> {
                    panelTablero.repaint();
                    return;
                }
            }
        }
        solicitudPendiente = false;
        mostrarSeleccionFichas = segundosCuentaRegresiva <= 0
                && tieneMinimoJugadores()
                && !modelo.isPartidaFinalizada()
                && modelo.esMiTurno()
                && !modelo.getFichasMovibles().isEmpty();
        panelTablero.iniciarAnimacionMovimiento(tipo == TipoActualizacionModelo.FICHA_MOVIDA ? modelo.getUltimoMovimiento() : null);
        if (tipo == TipoActualizacionModelo.PARTIDA_FINALIZADA) {
            var resultado = modelo.getResultadoFinalPartida();
            if (resultado != null) {
                StringBuilder texto = new StringBuilder("Ganador: " + resultado.getNombreGanador() + "\n\n");
                for (var fila : resultado.getRanking()) texto.append(fila.getPosicion()).append(". ").append(fila.getNombre()).append(" - ").append(fila.getPuntaje()).append(" puntos\n");
                JOptionPane.showMessageDialog(this, texto.toString(), "Partida finalizada", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }

    private ImageIcon obtenerImagenAvatar(String avatar) {
        String avatarValido = CatalogoAvatares.esValido(avatar) ? avatar : CatalogoAvatares.obtenerAvatarPorDefecto();
        return imagenesAvatares.computeIfAbsent(
                avatarValido,
                nombre -> {
                    URL recurso = getClass().getResource("/avatares/" + nombre + ".png");
                    if (recurso == null) {
                        return new ImageIcon();
                    }
                    ImageIcon original = new ImageIcon(recurso);
                    Image imagen = original.getImage().getScaledInstance(
                            80,
                            80,
                            Image.SCALE_SMOOTH
                    );
                    return new ImageIcon(imagen);
                }
        );
    }

    public void setControlConfigurarUsuario(IControlConfigurarUsuario controlConfigurarUsuario) {
        this.controlConfigurarUsuario = controlConfigurarUsuario;
        if (panelTablero != null) {
            panelTablero.repaint();
        }
    }

    private boolean puedeConfigurarUsuario() {
        return controlConfigurarUsuario != null && modelo.getJugadorLocal() != null
                && modelo.getEstadoConexion() == EstadoConexion.EN_SALA;
    }

    private void abrirConfiguracionUsuario() {
        if (!puedeConfigurarUsuario()) {
            return;
        }
        if (vistaConfiguracionUsuario != null && vistaConfiguracionUsuario.isDisplayable()) {
            vistaConfiguracionUsuario.toFront();
            return;
        }
        vistaConfiguracionUsuario =
                new VistaConfiguracionUsuario(
                        this,
                        controlConfigurarUsuario,
                        modelo
                );
        vistaConfiguracionUsuario.setVisible(true);
    }

    private class PanelTablero extends JPanel {

        private final Map<Integer, Rectangle2D> rectCasillas = new HashMap<>();
        private final Map<ColorJugador, List<Rectangle2D>> rectPasillos = new HashMap<>();
        private final Map<ColorJugador, List<Point>> puntosBase = new HashMap<>();
        private final Map<ColorJugador, Point> puntosMeta = new HashMap<>();

        private final Map<Long, Point2D.Double> posicionesVisuales = new HashMap<>();
        private final Map<Long, FichaDTO> ultimaFichaConocida = new HashMap<>();
        private final Map<Long, Queue<Point>> rutasPendientes = new HashMap<>();
        private FichaMovidaDTO ultimoMovimientoAnimado;
        private Timer timerAnimacion;

        private final Color GRIS_SEGURO = new Color(202, 202, 202);

        public PanelTablero() {
            setLayout(null);
            construirGeometriaTablero();
            configurarTimerAnimacion();
            inicializarPanelSolicitud();
            add(panelSolicitud);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    manejarClicPantalla(e.getPoint());
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    boolean sobreAvatar = puedeConfigurarUsuario() && boundsAvatarLocal != null && boundsAvatarLocal.contains(e.getPoint());
                    setCursor(Cursor.getPredefinedCursor(sobreAvatar
                            ? Cursor.HAND_CURSOR
                            : Cursor.DEFAULT_CURSOR
                    ));
                }
            });
        }

        private void configurarTimerAnimacion() {
            timerAnimacion = new Timer(16, e -> {
                boolean algunaEnMovimiento = false;
                double velocidad = 0.35;

                for (Map.Entry<Long, Point> entry : posicionesFichasPantalla.entrySet()) {
                    Long f = entry.getKey();
                    Point destinoFinal = entry.getValue();
                    Point2D.Double actual = posicionesVisuales.get(f);

                    if (actual == null) {
                        posicionesVisuales.put(f, new Point2D.Double(destinoFinal.x, destinoFinal.y));
                        continue;
                    }

                    Queue<Point> ruta = rutasPendientes.get(f);
                    Point objetivoActual = (ruta != null && !ruta.isEmpty()) ? ruta.peek() : destinoFinal;

                    double dx = objetivoActual.x - actual.x;
                    double dy = objetivoActual.y - actual.y;
                    double distancia = Math.hypot(dx, dy);

                    if (distancia > 2.0) {
                        actual.x += dx * velocidad;
                        actual.y += dy * velocidad;
                        algunaEnMovimiento = true;
                    } else {
                        actual.x = objetivoActual.x;
                        actual.y = objetivoActual.y;
                        if (ruta != null && !ruta.isEmpty()) {
                            ruta.poll();
                            algunaEnMovimiento = true;
                        }
                    }
                }

                repaint();

                if (!algunaEnMovimiento) {
                    timerAnimacion.stop();
                }
            });
        }

        public void iniciarAnimacionMovimiento(FichaMovidaDTO movimiento) {
            if (movimiento != null) {
                if (movimiento == ultimoMovimientoAnimado) {
                    return;
                }
                ultimoMovimientoAnimado = movimiento;
            }
            recalcularDestinosFichas(movimiento);
            if (!timerAnimacion.isRunning()) {
                timerAnimacion.start();
            }
            repaint();
        }

        private void manejarClicPantalla(Point p) {
            if (panelSolicitud.isVisible() && panelSolicitud.getBounds().contains(p)) {
                return;
            }
            if (puedeConfigurarUsuario() && boundsAvatarLocal != null && boundsAvatarLocal.contains(p)) {
                abrirConfiguracionUsuario();
                return;
            }
            if (boundsBotonListo != null && boundsBotonListo.contains(p)) {
                alternarListoJugadorLocal();
                return;
            }
            if (segundosCuentaRegresiva > 0
                    || !tieneMinimoJugadores()
                    || solicitudPendiente
                    || modelo.isPartidaFinalizada()
                    || !modelo.esMiTurno()
                    || timerAnimacion.isRunning()) {
                return;
            }
            if (boundsDado != null && boundsDado.contains(p)) {
                if (puedeTirar()) {
                    solicitudPendiente = true;
                    controlador.solicitarLanzarDado();
                }
                return;
            }
            if (!mostrarSeleccionFichas) return;
            for (FichaDTO f : modelo.getFichasMovibles()) {
                Point centro = posicionesFichasPantalla.get(f.getIdFicha());
                if (centro != null && centro.distance(p) <= 18) {
                    solicitudPendiente = true;
                    mostrarSeleccionFichas = false;
                    if (f.getEstado() == EstadoFicha.EN_BASE) controlador.solicitarIncorporarFicha(f.getIdFicha());
                    else controlador.solicitarMoverFicha(f.getIdFicha());
                    repaint();
                    return;
                }
            }
        }

        private void construirGeometriaTablero() {
            int boardX = 280;
            int boardY = 30;
            int boardSize = 660;

            double baseSize = boardSize * 0.36;
            double armWidth = boardSize - 2 * baseSize;
            double colW = armWidth / 3.0;
            double step = baseSize / 8.0;

            double northX = boardX + baseSize;
            rectCasillas.put(34, new Rectangle2D.Double(northX + colW, boardY, colW, step));

            int[] northLeft = {35, 36, 37, 38, 39, 40, 41, 42};
            for (int r = 0; r < 8; r++) {
                rectCasillas.put(northLeft[r], new Rectangle2D.Double(northX, boardY + r * step, colW, step));
            }

            int[] northRight = {33, 32, 31, 30, 29, 28, 27, 26};
            for (int r = 0; r < 8; r++) {
                rectCasillas.put(northRight[r], new Rectangle2D.Double(northX + 2 * colW, boardY + r * step, colW, step));
            }

            List<Rectangle2D> pasilloAmarillo = new ArrayList<>();
            for (int r = 1; r <= 7; r++) {
                pasilloAmarillo.add(new Rectangle2D.Double(northX + colW, boardY + r * step, colW, step));
            }
            rectPasillos.put(ColorJugador.AMARILLO, pasilloAmarillo);

            double southY = boardY + baseSize + armWidth;
            rectCasillas.put(68, new Rectangle2D.Double(northX + colW, southY + 7 * step, colW, step));

            int[] southLeft = {60, 61, 62, 63, 64, 65, 66, 67};
            for (int r = 0; r < 8; r++) {
                rectCasillas.put(southLeft[r], new Rectangle2D.Double(northX, southY + r * step, colW, step));
            }

            int[] southRight = {8, 7, 6, 5, 4, 3, 2, 1};
            for (int r = 0; r < 8; r++) {
                rectCasillas.put(southRight[r], new Rectangle2D.Double(northX + 2 * colW, southY + r * step, colW, step));
            }

            List<Rectangle2D> pasilloRojo = new ArrayList<>();
            for (int r = 6; r >= 0; r--) {
                pasilloRojo.add(new Rectangle2D.Double(northX + colW, southY + r * step, colW, step));
            }
            rectPasillos.put(ColorJugador.ROJO, pasilloRojo);

            double westY = boardY + baseSize;
            rectCasillas.put(51, new Rectangle2D.Double(boardX, westY + colW, step, colW));

            int[] westTop = {50, 49, 48, 47, 46, 45, 44, 43};
            for (int c = 0; c < 8; c++) {
                rectCasillas.put(westTop[c], new Rectangle2D.Double(boardX + c * step, westY, step, colW));
            }

            int[] westBottom = {52, 53, 54, 55, 56, 57, 58, 59};
            for (int c = 0; c < 8; c++) {
                rectCasillas.put(westBottom[c], new Rectangle2D.Double(boardX + c * step, westY + 2 * colW, step, colW));
            }

            List<Rectangle2D> pasilloVerde = new ArrayList<>();
            for (int c = 1; c <= 7; c++) {
                pasilloVerde.add(new Rectangle2D.Double(boardX + c * step, westY + colW, step, colW));
            }
            rectPasillos.put(ColorJugador.VERDE, pasilloVerde);

            double eastX = boardX + baseSize + armWidth;
            rectCasillas.put(17, new Rectangle2D.Double(eastX + 7 * step, westY + colW, step, colW));

            int[] eastTop = {25, 24, 23, 22, 21, 20, 19, 18};
            for (int c = 0; c < 8; c++) {
                rectCasillas.put(eastTop[c], new Rectangle2D.Double(eastX + c * step, westY, step, colW));
            }

            int[] eastBottom = {9, 10, 11, 12, 13, 14, 15, 16};
            for (int c = 0; c < 8; c++) {
                rectCasillas.put(eastBottom[c], new Rectangle2D.Double(eastX + c * step, westY + 2 * colW, step, colW));
            }

            List<Rectangle2D> pasilloAzul = new ArrayList<>();
            for (int c = 6; c >= 0; c--) {
                pasilloAzul.add(new Rectangle2D.Double(eastX + c * step, westY + colW, step, colW));
            }
            rectPasillos.put(ColorJugador.AZUL, pasilloAzul);

            puntosBase.put(ColorJugador.AMARILLO, generarPuntosBase(boardX, boardY, (int) baseSize));
            puntosBase.put(ColorJugador.AZUL, generarPuntosBase((int) eastX, boardY, (int) baseSize));
            puntosBase.put(ColorJugador.ROJO, generarPuntosBase((int) eastX, (int) southY, (int) baseSize));
            puntosBase.put(ColorJugador.VERDE, generarPuntosBase(boardX, (int) southY, (int) baseSize));

            int cx = boardX + boardSize / 2;
            int cy = boardY + boardSize / 2;
            puntosMeta.put(ColorJugador.AMARILLO, new Point(cx, cy - 35));
            puntosMeta.put(ColorJugador.AZUL, new Point(cx + 35, cy));
            puntosMeta.put(ColorJugador.ROJO, new Point(cx, cy + 35));
            puntosMeta.put(ColorJugador.VERDE, new Point(cx - 35, cy));
        }

        private ColorJugador obtenerColorPersonalizado(ColorJugador colorLogico) {
            return modelo.getJugadores()
                    .stream()
                    .filter(jugador -> jugador.getColor() == colorLogico)
                    .findFirst()
                    .map(JugadorDTO::getColorPersonalizado)
                    .orElse(colorLogico);
        }

        private List<Point> generarPuntosBase(int x, int y, int size) {
            int cx = x + size / 2;
            int cy = y + size / 2;
            int off = 32;
            List<Point> pts = new ArrayList<>();
            pts.add(new Point(cx - off, cy - off));
            pts.add(new Point(cx + off, cy - off));
            pts.add(new Point(cx - off, cy + off));
            pts.add(new Point(cx + off, cy + off));
            return pts;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            GradientPaint gp = new GradientPaint(0, 0, new Color(72, 229, 154), 0, h, new Color(11, 56, 122));
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);

            int boardX = 280;
            int boardY = 30;
            int boardSize = 660;
            int baseSize = (int) (boardSize * 0.36);
            int armWidth = boardSize - 2 * baseSize;

            Color cAmarillo = obtenerColorAwt(ColorJugador.AMARILLO);
            Color cAzul = obtenerColorAwt(ColorJugador.AZUL);
            Color cRojo = obtenerColorAwt(ColorJugador.ROJO);
            Color cVerde = obtenerColorAwt(ColorJugador.VERDE);

            g2.setColor(Color.WHITE);
            g2.fillRect(boardX, boardY, boardSize, boardSize);

            dibujarBaseEsquina(g2, boardX, boardY, baseSize, cAmarillo);
            dibujarBaseEsquina(g2, boardX + baseSize + armWidth, boardY, baseSize, cAzul);
            dibujarBaseEsquina(g2, boardX + baseSize + armWidth, boardY + baseSize + armWidth, baseSize, cRojo);
            dibujarBaseEsquina(g2, boardX, boardY + baseSize + armWidth, baseSize, cVerde);

            pintarListaRectangulos(g2, rectPasillos.get(ColorJugador.AMARILLO), cAmarillo);
            pintarListaRectangulos(g2, rectPasillos.get(ColorJugador.AZUL), cAzul);
            pintarListaRectangulos(g2, rectPasillos.get(ColorJugador.ROJO), cRojo);
            pintarListaRectangulos(g2, rectPasillos.get(ColorJugador.VERDE), cVerde);

            int cantidad = modelo.getConfiguracionPartida() == null ? 4 : modelo.getConfiguracionPartida().getCasillasSegurasPorAla();
            cantidad = Math.max(1, Math.min(cantidad, 8));
            Set<Integer> seguras = new HashSet<>();
            for (int k = 1; k <= cantidad; k++) {
                int pos = (int) Math.round(k * 17.0 / (cantidad + 1));
                seguras.add(pos == 5 ? 6 : pos);
            }
            ColorJugador[] colores = {ColorJugador.ROJO, ColorJugador.AZUL, ColorJugador.AMARILLO, ColorJugador.VERDE};
            for (int num = 1; num <= 68; num++) {
                Rectangle2D r = rectCasillas.get(num);
                if (r == null) continue;
                int relativa = (num - 1) % 17 + 1;
                Color colorCasilla = relativa == 5 ? obtenerColorAwt(colores[(num - 1) / 17]) : seguras.contains(relativa) ? GRIS_SEGURO : Color.WHITE;

                g2.setColor(colorCasilla);
                g2.fill(r);
                g2.setColor(Color.DARK_GRAY);
                g2.draw(r);

                boolean esFondoClaro = (colorCasilla == Color.WHITE || colorCasilla == GRIS_SEGURO);
                g2.setColor(esFondoClaro ? Color.DARK_GRAY : Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                String txt = String.valueOf(num);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(txt,
                        (int) (r.getCenterX() - fm.stringWidth(txt) / 2.0),
                        (int) (r.getCenterY() + fm.getAscent() / 2.0 - 2));
            }

            dibujarCentroMeta(g2, boardX + baseSize, boardY + baseSize, armWidth, cAmarillo, cAzul, cRojo, cVerde);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(boardX, boardY, boardSize, boardSize);

            dibujarJugadoresLaterales(g2, w, h);
            dibujarDadoYEstado(g2, w, h);
            dibujarFichas(g2);

            if (segundosCuentaRegresiva > 0 && tieneMinimoJugadores()) {
                dibujarOverlayCuentaRegresiva(g2, boardX, boardY, boardSize);
            }
        }

        private void dibujarOverlayCuentaRegresiva(Graphics2D g2, int boardX, int boardY, int boardSize) {
            int cx = boardX + boardSize / 2;
            int cy = boardY + boardSize / 2;

            g2.setColor(new Color(10, 22, 45, 175));
            g2.fillRoundRect(cx - 145, cy - 110, 290, 220, 32, 32);

            g2.setColor(new Color(255, 215, 0));
            g2.setStroke(new BasicStroke(3.5f));
            g2.drawRoundRect(cx - 145, cy - 110, 290, 220, 32, 32);
            g2.setStroke(new BasicStroke(1f));

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            String titulo = "INICIANDO PARTIDA";
            FontMetrics fmTit = g2.getFontMetrics();
            g2.drawString(titulo, cx - fmTit.stringWidth(titulo) / 2, cy - 58);

            g2.setColor(new Color(72, 229, 154));
            g2.setFont(new Font("SansSerif", Font.BOLD, 88));
            String num = String.valueOf(segundosCuentaRegresiva);
            FontMetrics fmNum = g2.getFontMetrics();
            g2.drawString(num, cx - fmNum.stringWidth(num) / 2, cy + 32);

            g2.setColor(new Color(220, 230, 245));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
            String sub = "¡Prepárate!";
            FontMetrics fmSub = g2.getFontMetrics();
            g2.drawString(sub, cx - fmSub.stringWidth(sub) / 2, cy + 78);
        }

        private void dibujarBaseEsquina(Graphics2D g2, int x, int y, int size, Color color) {
            g2.setColor(color);
            g2.fillRect(x, y, size, size);

            int pad = 22;
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(4));
            g2.drawOval(x + pad, y + pad, size - 2 * pad, size - 2 * pad);

            int innerPad = 52;
            g2.fillOval(x + innerPad, y + innerPad, size - 2 * innerPad, size - 2 * innerPad);
            g2.setStroke(new BasicStroke(1));
        }

        private void pintarListaRectangulos(Graphics2D g2, List<Rectangle2D> lista, Color color) {
            if (lista == null) return;
            for (Rectangle2D r : lista) {
                g2.setColor(color);
                g2.fill(r);
                g2.setColor(Color.DARK_GRAY);
                g2.draw(r);
            }
        }

        private void dibujarCentroMeta(Graphics2D g2, int x, int y, int size,
                                       Color cNorte, Color cEste, Color cSur, Color cOeste) {
            int cx = x + size / 2;
            int cy = y + size / 2;

            g2.setColor(cNorte);
            g2.fillPolygon(new int[]{x, x + size, cx}, new int[]{y, y, cy}, 3);

            g2.setColor(cEste);
            g2.fillPolygon(new int[]{x + size, x + size, cx}, new int[]{y, y + size, cy}, 3);

            g2.setColor(cSur);
            g2.fillPolygon(new int[]{x, x + size, cx}, new int[]{y + size, y + size, cy}, 3);

            g2.setColor(cOeste);
            g2.fillPolygon(new int[]{x, x, cx}, new int[]{y, y + size, cy}, 3);

            g2.setColor(Color.BLACK);
            g2.drawRect(x, y, size, size);
            g2.drawLine(x, y, x + size, y + size);
            g2.drawLine(x + size, y, x, y + size);
        }

        private void dibujarJugadoresLaterales(Graphics2D g2, int w, int h) {
            boundsBotonListo = null;
            boundsAvatarLocal = null;
            sincronizarOrdenLlegada();
            for (int slot = 0; slot < ordenLlegada.size() && slot < MAX_JUGADORES; slot++) {
                JugadorDTO jug = ordenLlegada.get(slot);
                Point pos = obtenerPosicionPorColor(jug.getColor(), w, h);
                dibujarAvatarJugador(g2, pos.x, pos.y, jug, slot == 0);
                boolean esJugadorLocal = Objects.equals(jug.getIdJugador(), modelo.getIdJugadorLocal());
                if (esJugadorLocal && puedeConfigurarUsuario()) {
                    boundsAvatarLocal = new Rectangle(pos.x - 3, pos.y - 3, 94, 94);
                    dibujarIconoEditar(g2, pos.x, pos.y);
                }
                if (debeMostrarBotonListo() && esJugadorLocal) {
                    dibujarBotonListo(g2, pos.x, pos.y, jug.getIdJugador());
                }
            }
        }

        private void dibujarIconoEditar(Graphics2D g2, int x, int y) {
            Graphics2D g = (Graphics2D) g2.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int iconoX = x + 63;
                int iconoY = y + 63;
                int tamano = 28;
                g.setColor(new Color(124, 58, 237));
                g.fillOval(iconoX, iconoY, tamano, tamano);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2));
                g.drawOval(iconoX, iconoY, tamano, tamano);
                g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.drawLine(iconoX + 9, iconoY + 19, iconoX + 19, iconoY + 9);
                g.setStroke(new BasicStroke(1));
                g.drawLine(iconoX + 7, iconoY + 21, iconoX + 11, iconoY + 20);
            } finally {
                g.dispose();
            }
        }

        private void dibujarBotonListo(Graphics2D g2, int x, int y, Long idJugador) {
            boolean listo = jugadoresListosLocalmente.contains(idJugador);
            Rectangle btnRect = new Rectangle(x - 10, y + 112, 100, 26);
            boundsBotonListo = btnRect;

            g2.setColor(listo ? new Color(46, 160, 67) : new Color(230, 140, 0));
            g2.fillRoundRect(btnRect.x, btnRect.y, btnRect.width, btnRect.height, 12, 12);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRoundRect(btnRect.x, btnRect.y, btnRect.width, btnRect.height, 12, 12);
            g2.setStroke(new BasicStroke(1f));

            String texto = listo ? "LISTO ✓" : "MARCAR LISTO";
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texto,
                    btnRect.x + (btnRect.width - fm.stringWidth(texto)) / 2,
                    btnRect.y + 17);
        }

        private void dibujarAvatarJugador(Graphics2D g2, int x, int y, JugadorDTO jugador, boolean esAnfitrion) {
            if (jugador == null) {
                return;
            }
            boolean enTurno = segundosCuentaRegresiva <= 0
                    && tieneMinimoJugadores()
                    && Objects.equals(jugador.getIdJugador(), modelo.getIdJugadorActual());
            Graphics2D grafico = (Graphics2D) g2.create();
            try {
                grafico.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                grafico.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                if (enTurno) {
                    grafico.setColor(new Color(255, 255, 255, 90));
                    grafico.fillRoundRect(x - 15, y - 15, 110, 130, 20, 20);
                    grafico.setColor(Color.YELLOW);
                    grafico.setStroke(new BasicStroke(3));
                    grafico.drawRoundRect(x - 15, y - 15, 110, 130, 20, 20);
                }
                if (esAnfitrion) {
                    grafico.setColor(new Color(255, 230, 100));
                    grafico.setFont(new Font("SansSerif", Font.BOLD, 11));
                    String tag = "ANFITRIÓN";
                    FontMetrics fmTag = grafico.getFontMetrics();
                    grafico.drawString(tag, x + 40 - fmTag.stringWidth(tag) / 2, y - 6);
                }
                grafico.setColor(obtenerColorAwt(jugador.getColor()));
                grafico.fillOval(x - 3, y - 3, 86, 86);
                grafico.setColor(Color.WHITE);
                grafico.setStroke(new BasicStroke(2));
                grafico.drawOval(x - 3, y - 3, 86, 86);
                ImageIcon avatar = obtenerImagenAvatar(jugador.getAvatar());
                if (avatar.getIconWidth() > 0) {
                    grafico.drawImage(avatar.getImage(), x, y, 80, 80, this);
                } else {
                    grafico.setColor(Color.WHITE);
                    grafico.setFont(new Font("SansSerif", Font.BOLD, 30));
                    grafico.drawString("?", x + 30, y + 50);
                }
                grafico.setColor(Color.WHITE);
                grafico.setFont(new Font("SansSerif", Font.BOLD, 15));
                FontMetrics fm = grafico.getFontMetrics();
                String nombre = jugador.getNombre();
                grafico.drawString(nombre, x + 40 - fm.stringWidth(nombre) / 2, y + 103);
            } finally {
                grafico.dispose();
            }
        }

        private void dibujarDadoYEstado(Graphics2D g2, int w, int h) {
            g2.setColor(new Color(0, 0, 0, 140));
            g2.fillRoundRect(280, 702, 660, 34, 12, 12);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.drawString(lblTurno.getText() + "  |  " + lblMensaje.getText(), 295, 724);

            if (!tieneMinimoJugadores() || segundosCuentaRegresiva > 0 || modelo.getEstadoConexion() != EstadoConexion.EN_PARTIDA) {
                boundsDado = null;
                return;
            }

            JugadorDTO activo = obtenerJugadorActual();
            ColorJugador colorTurno = (activo != null && activo.getColor() != null) ? activo.getColor() : ColorJugador.AMARILLO;
            boolean debeTirarDado = puedeTirar();
            boolean esPrimerTiroTurno = !Objects.equals(modelo.getIdJugadorActual(), modelo.getIdJugadorUltimoLanzamiento());

            int dadoX;
            int dadoY;
            switch (colorTurno) {
                case AZUL -> {
                    dadoX = w - 110;
                    dadoY = 105;
                }
                case VERDE -> {
                    dadoX = 35;
                    dadoY = h - 225;
                }
                case ROJO -> {
                    dadoX = w - 110;
                    dadoY = h - 225;
                }
                case AMARILLO -> {
                    dadoX = 35;
                    dadoY = 105;
                }
                default -> {
                    dadoX = 35;
                    dadoY = 105;
                }
            }

            int tam = 72;
            boundsDado = new Rectangle(dadoX, dadoY, tam, tam);

            if (debeTirarDado) {
                g2.setColor(new Color(255, 235, 59, 130));
                g2.fillRoundRect(dadoX - 7, dadoY - 7, tam + 14, tam + 14, 24, 24);
                g2.setColor(Color.YELLOW);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawRoundRect(dadoX - 7, dadoY - 7, tam + 14, tam + 14, 24, 24);
                g2.setStroke(new BasicStroke(1f));
            }

            g2.setColor(new Color(0, 0, 0, 90));
            g2.fillRoundRect(dadoX + 4, dadoY + 6, tam, tam, 18, 18);

            g2.setColor(new Color(215, 215, 222));
            g2.fillRoundRect(dadoX, dadoY + 3, tam, tam, 18, 18);

            GradientPaint gpDado = new GradientPaint(
                    dadoX, dadoY, Color.WHITE,
                    dadoX + tam, dadoY + tam, new Color(238, 238, 242));
            g2.setPaint(gpDado);
            g2.fillRoundRect(dadoX, dadoY, tam, tam, 18, 18);

            g2.setColor(debeTirarDado ? new Color(230, 140, 0) : new Color(60, 60, 65));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(dadoX, dadoY, tam, tam, 18, 18);
            g2.setStroke(new BasicStroke(1f));

            if (esPrimerTiroTurno) {
                if (debeTirarDado) {
                    dibujarSimboloTirar(g2, dadoX, dadoY, tam);
                }
            } else {
                int valor = (modelo != null) ? modelo.getResultadoDado() : 1;
                dibujarPuntosDado(g2, dadoX, dadoY, tam, valor);
            }

            g2.setColor(debeTirarDado ? Color.YELLOW : Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            String textoDado = debeTirarDado ? "TIRAR" : "DADO";
            FontMetrics fmTxt = g2.getFontMetrics();
            g2.drawString(textoDado, dadoX + (tam - fmTxt.stringWidth(textoDado)) / 2, dadoY + tam + 17);
        }

        private void dibujarSimboloTirar(Graphics2D g2, int x, int y, int tam) {
            g2.setColor(new Color(235, 95, 75));
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawArc(x + 18, y + 16, tam - 36, tam - 36, 40, 265);

            int[] px = {x + tam - 19, x + tam - 13, x + tam - 24};
            int[] py = {y + 24, y + 32, y + 32};
            g2.fillPolygon(px, py, 3);

            g2.setFont(new Font("SansSerif", Font.BOLD, 20));
            FontMetrics fm = g2.getFontMetrics();
            String signo = "?";
            g2.drawString(signo,
                    x + (tam - fm.stringWidth(signo)) / 2,
                    y + (tam + fm.getAscent()) / 2 - 3);
            g2.setStroke(new BasicStroke(1f));
        }

        private void dibujarPuntosDado(Graphics2D g2, int x, int y, int tam, int valor) {
            int r = 7;
            int c = tam / 2;
            int izq = (int) (tam * 0.26);
            int der = (int) (tam * 0.74);
            int arr = (int) (tam * 0.26);
            int abj = (int) (tam * 0.74);

            Color colorPunto = (valor == 1 || valor == 6) ? new Color(195, 25, 25) : new Color(30, 30, 35);

            List<Point> puntos = new ArrayList<>();
            switch (valor) {
                case 1 -> puntos.add(new Point(x + c, y + c));
                case 2 -> {
                    puntos.add(new Point(x + izq, y + arr));
                    puntos.add(new Point(x + der, y + abj));
                }
                case 3 -> {
                    puntos.add(new Point(x + izq, y + arr));
                    puntos.add(new Point(x + c, y + c));
                    puntos.add(new Point(x + der, y + abj));
                }
                case 4 -> {
                    puntos.add(new Point(x + izq, y + arr));
                    puntos.add(new Point(x + der, y + arr));
                    puntos.add(new Point(x + izq, y + abj));
                    puntos.add(new Point(x + der, y + abj));
                }
                case 5 -> {
                    puntos.add(new Point(x + izq, y + arr));
                    puntos.add(new Point(x + der, y + arr));
                    puntos.add(new Point(x + c, y + c));
                    puntos.add(new Point(x + izq, y + abj));
                    puntos.add(new Point(x + der, y + abj));
                }
                case 6 -> {
                    puntos.add(new Point(x + izq, y + arr));
                    puntos.add(new Point(x + der, y + arr));
                    puntos.add(new Point(x + izq, y + c));
                    puntos.add(new Point(x + der, y + c));
                    puntos.add(new Point(x + izq, y + abj));
                    puntos.add(new Point(x + der, y + abj));
                }
                default -> puntos.add(new Point(x + c, y + c));
            }

            for (Point pt : puntos) {
                g2.setColor(new Color(255, 255, 255, 180));
                g2.fillOval(pt.x - r, pt.y - r + 1, r * 2, r * 2);

                g2.setColor(colorPunto);
                g2.fillOval(pt.x - r, pt.y - r, r * 2, r * 2);
            }
        }

        private void recalcularDestinosFichas(FichaMovidaDTO movimiento) {
            posicionesFichasPantalla.clear();
            List<FichaDTO> fichas = new ArrayList<>(modelo.getFichas());
            fichas.sort(Comparator.comparing(FichaDTO::getIdFicha));
            Map<Integer, Integer> total = new HashMap<>();
            Map<Integer, Integer> indices = new HashMap<>();
            Map<Long, Integer> porJugador = new HashMap<>();
            for (FichaDTO f : fichas) {
                if (f.getEstado() == EstadoFicha.EN_TABLERO && f.getNumeroCasilla() != null) total.merge(f.getNumeroCasilla(), 1, Integer::sum);
            }
            for (FichaDTO f : fichas) {
                int idx = porJugador.merge(f.getIdJugador(), 1, Integer::sum) - 1;
                Point centro = calcularCentroFicha(f, f.getColor(), idx, total, indices);
                if (centro != null) {
                    posicionesFichasPantalla.put(f.getIdFicha(), centro);
                    actualizarRutaCasillaPorCasilla(f, centro, movimiento);
                }
            }
        }

        private Point centroCasilla(int numero) {
            Rectangle2D r = rectCasillas.get(numero);
            return r == null ? null : new Point((int) r.getCenterX(), (int) r.getCenterY());
        }

        private Point centroPasillo(ColorJugador color, int paso) {
            if (paso == 8) return puntosMeta.get(color);
            if (paso == 0) {
                int ultima = switch (color) {
                    case ROJO -> 68;
                    case AZUL -> 17;
                    case AMARILLO -> 34;
                    case VERDE -> 51;
                    default -> 68;
                };
                return centroCasilla(ultima);
            }
            Rectangle2D r = rectPasillos.get(color).get(paso - 1);
            return new Point((int) r.getCenterX(), (int) r.getCenterY());
        }

        private void actualizarRutaCasillaPorCasilla(FichaDTO f, Point destinoFinal, FichaMovidaDTO movimiento) {
            Long id = f.getIdFicha();
            FichaDTO previo = ultimaFichaConocida.put(id, f);
            if (previo == null) {
                return;
            }
            if (movimiento != null
                    && Objects.equals(movimiento.getIdFicha(), id)) {

                System.out.println("===== ANIMACION =====");
                System.out.println("Ficha: " + id);
                System.out.println("Casilla anterior: "
                        + previo.getNumeroCasilla());
                System.out.println("Casilla destino: "
                        + f.getNumeroCasilla());
                System.out.println("Pasos anteriores: "
                        + previo.getPasosDados());
                System.out.println("Pasos actuales: "
                        + f.getPasosDados());
                System.out.println("Valor utilizado: "
                        + movimiento.getValorUsado());
                System.out.println("=====================");
            }
            if (f.getEstado() == EstadoFicha.EN_BASE) {
                rutasPendientes.remove(id);
                return;
            }
            if (movimiento == null || !Objects.equals(movimiento.getIdFicha(), id)) {
                return;
            }
            if (previo.getEstado() == f.getEstado()
                    && previo.getPasosDados() == f.getPasosDados()
                    && Objects.equals(
                    previo.getNumeroCasilla(),
                    f.getNumeroCasilla())) {
                if (f.getEstado() != EstadoFicha.EN_PASILLO) {
                    return;
                }
            }
            if (previo.getEstado() != EstadoFicha.EN_TABLERO && previo.getEstado() != EstadoFicha.EN_PASILLO) {
                return;
            }
            Queue<Point> cola = new ArrayDeque<>();
            int restantes = movimiento.getValorUsado();
            int paso = previo.getPasosDados();
            if (previo.getEstado() == EstadoFicha.EN_TABLERO) {
                if (previo.getNumeroCasilla() == null) {
                    return;
                }
                int casilla = previo.getNumeroCasilla();
                while (restantes > 0 && paso < 63) {
                    casilla = casilla % 68 + 1;
                    Point centro = centroCasilla(casilla);
                    if (centro != null) {
                        cola.add(centro);
                    }
                    paso++;
                    restantes--;
                }
                if (f.getEstado() == EstadoFicha.EN_TABLERO) {
                    cola.add(destinoFinal);
                    rutasPendientes.put(id, cola);
                    return;
                }
                paso = 0;
            }
            int direccion = 1;
            while (restantes > 0) {
                if (paso == 8) {
                    direccion = -1;
                } else if (paso == 0) {
                    direccion = 1;
                }
                paso += direccion;
                Point centro = centroPasillo(f.getColor(), paso);
                if (centro != null) {
                    cola.add(centro);
                }
                restantes--;
            }
            cola.add(destinoFinal);
            rutasPendientes.put(id, cola);
        }

        private void dibujarFichas(Graphics2D g2) {
            for (FichaDTO f : modelo.getFichas()) {
                Long id = f.getIdFicha();
                Point destino = posicionesFichasPantalla.get(id);
                if (destino == null) continue;
                Point2D.Double pos = posicionesVisuales.computeIfAbsent(id, k -> new Point2D.Double(destino.x, destino.y));
                boolean movible = mostrarSeleccionFichas && modelo.getFichasMovibles().stream().anyMatch(m -> Objects.equals(m.getIdFicha(), id));
                dibujarFichaIndividual(g2, new Point((int) Math.round(pos.x), (int) Math.round(pos.y)), obtenerColorAwt(f.getColor()), id, movible);
            }
        }

        private Point calcularCentroFicha(FichaDTO f, ColorJugador color, int indiceEnJugador,
                                          Map<Integer, Integer> totalPorCasilla,
                                          Map<Integer, Integer> indiceActualPorCasilla) {
            if (f.getEstado() == EstadoFicha.EN_BASE) {
                List<Point> pts = puntosBase.get(color);
                if (pts != null && indiceEnJugador < pts.size()) {
                    return pts.get(indiceEnJugador);
                }
            } else if (f.getEstado() == EstadoFicha.EN_TABLERO && f.getNumeroCasilla() != null) {
                int num = f.getNumeroCasilla();
                Rectangle2D r = rectCasillas.get(num);
                if (r != null) {
                    int total = totalPorCasilla.getOrDefault(num, 1);
                    int pos = indiceActualPorCasilla.getOrDefault(num, 0);
                    indiceActualPorCasilla.put(num, pos + 1);

                    if (total <= 1) {
                        return new Point((int) r.getCenterX(), (int) r.getCenterY());
                    }

                    double factor = (pos - (total - 1) / 2.0);
                    if (r.getWidth() >= r.getHeight()) {
                        int sepX = (int) Math.min(22, r.getWidth() * 0.36);
                        return new Point((int) Math.round(r.getCenterX() + factor * sepX), (int) r.getCenterY());
                    } else {
                        int sepY = (int) Math.min(22, r.getHeight() * 0.36);
                        return new Point((int) r.getCenterX(), (int) Math.round(r.getCenterY() + factor * sepY));
                    }
                }
            } else if (f.getEstado() == EstadoFicha.EN_PASILLO) {
                return centroPasillo(color, Math.max(0, Math.min(f.getPasosDados(), 7)));
            } else if (f.getEstado() == EstadoFicha.EN_META) {
                Point meta = puntosMeta.get(color);
                if (meta != null) return new Point(meta.x + (indiceEnJugador % 2) * 12 - 6, meta.y + (indiceEnJugador / 2) * 12 - 6);
            }
            return null;
        }

        private void dibujarFichaIndividual(Graphics2D g2, Point centro, Color color, Long id, boolean resaltada) {
            int radio = 11;

            if (resaltada) {
                g2.setColor(new Color(255, 255, 255, 210));
                g2.fillOval(centro.x - radio - 5, centro.y - radio - 5, (radio + 5) * 2, (radio + 5) * 2);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2));
                g2.drawOval(centro.x - radio - 5, centro.y - radio - 5, (radio + 5) * 2, (radio + 5) * 2);
                g2.setStroke(new BasicStroke(1));
            }

            g2.setColor(color);
            g2.fillOval(centro.x - radio, centro.y - radio, radio * 2, radio * 2);

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2));
            g2.drawOval(centro.x - radio + 3, centro.y - radio + 3, (radio - 3) * 2, (radio - 3) * 2);
            g2.setStroke(new BasicStroke(1));

            g2.setColor(Color.BLACK);
            g2.drawOval(centro.x - radio, centro.y - radio, radio * 2, radio * 2);
        }

        private Color obtenerColorAwt(ColorJugador colorLogico) {
            if (colorLogico == null) {
                return Color.GRAY;
            }
            JugadorDTO jugador = modelo.getJugadores()
                    .stream()
                    .filter(j -> j.getColor() == colorLogico)
                    .findFirst()
                    .orElse(null);
            if (jugador == null) {
                return paletaVisual.getOrDefault(colorLogico, Color.GRAY);
            }
            ColorJugador colorVisual = modelo.obtenerColorVisual(jugador.getIdJugador());
            if (colorVisual == null) {colorVisual = jugador.getColorPersonalizado();}
            return paletaVisual.getOrDefault(colorVisual, Color.GRAY);
        }
    }
}