package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlPartida;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.IObservador;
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
    private final IModeloCliente modelo;
    private final IControlPartida controlador;
    private final JLabel lblTurno = new JLabel();
    private final JLabel lblMensaje = new JLabel();
    private PanelTablero panelTablero;
    private final Map<Long, Point> posicionesFichasPantalla = new HashMap<>();
    private final Map<ColorJugador, Color> paletaVisual = new HashMap<>();
    private Rectangle boundsDado;
    private boolean mostrarSeleccionFichas;
    private boolean solicitudPendiente;
    private final Map<String, ImageIcon> imagenesAvatares = new HashMap<>();

    public VistaJuego(IControlPartida controlador, IModeloCliente modelo) {
        this.controlador = Objects.requireNonNull(controlador);
        this.modelo = Objects.requireNonNull(modelo);
        inicializarPaletaPorDefecto();
        configurarVentana();
        modelo.agregarObserver(this);
        actualizar(TipoActualizacionModelo.PARTIDA_INICIADA);
    }

    private void inicializarPaletaPorDefecto() {
        paletaVisual.put(ColorJugador.ROJO, new Color(192, 18, 18));
        paletaVisual.put(ColorJugador.AMARILLO, new Color(214, 206, 0));
        paletaVisual.put(ColorJugador.AZUL, new Color(46, 98, 179));
        paletaVisual.put(ColorJugador.VERDE, new Color(78, 138, 36));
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
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        panelTablero = new PanelTablero();
        panelTablero.setPreferredSize(new Dimension(1220, 750));
        setContentPane(panelTablero);
        pack();
        setLocationRelativeTo(null);
    }

    @Override public void dispose() {
        modelo.eliminarObserver(this);
        if (panelTablero != null) panelTablero.timerAnimacion.stop();
        super.dispose();
    }

    private JugadorDTO obtenerJugadorActual() {
        return modelo.getJugadores().stream()
                .filter(j -> Objects.equals(j.getIdJugador(), modelo.getIdJugadorActual()))
                .findFirst().orElse(null);
    }

    private boolean puedeTirar() {
        return !solicitudPendiente && !modelo.isPartidaFinalizada()
                && modelo.getIdJugadorLocal() != null && modelo.esMiTurno()
                && modelo.getFichasMovibles().isEmpty();
    }

    @Override public void actualizar(TipoActualizacionModelo tipo) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> actualizar(tipo));
            return;
        }
        JugadorDTO activo = obtenerJugadorActual();
        lblTurno.setText("Turno: " + (activo == null ? "-" : activo.getNombre()));
        switch (tipo) {
            case PARTIDA_INICIADA, TURNO_CAMBIADO -> lblMensaje.setText(modelo.esMiTurno() ? "Lanza el dado." : "Esperando al jugador en turno.");
            case DADO_LANZADO -> lblMensaje.setText("Dado: " + modelo.getResultadoDado() + (modelo.getFichasMovibles().isEmpty() ? ". Sin fichas disponibles." : ". Selecciona una ficha."));
            case FICHA_INCORPORADA -> lblMensaje.setText(modelo.getUltimaIncorporacion() != null && modelo.getUltimaIncorporacion().huboCaptura() ? "¡Captura en la salida!" : "Ficha incorporada.");
            case FICHA_MOVIDA -> {
                var m = modelo.getUltimoMovimiento();
                lblMensaje.setText(m == null ? "Ficha movida." : m.isBonoPendiente() ? "Bono de " + m.getValorBono() + " casillas." : m.isBonoPerdido() ? "Bono perdido." : m.isHuboCaptura() ? "¡Captura!" : "Ficha movida.");
            }
            case PENALIZACION -> lblMensaje.setText("¡Penalización por tres seises!");
            case LANZAMIENTO_RECHAZADO, MOVIMIENTO_RECHAZADO, INCORPORACION_RECHAZADA -> lblMensaje.setText(modelo.getUltimoError());
            case PARTIDA_FINALIZADA -> lblMensaje.setText("¡Partida finalizada!");
            default -> { return; }
        }
        solicitudPendiente = false;
        mostrarSeleccionFichas = !modelo.isPartidaFinalizada() && modelo.esMiTurno() && !modelo.getFichasMovibles().isEmpty();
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

    private class PanelTablero extends JPanel {

        private final Map<Integer, Rectangle2D> rectCasillas = new HashMap<>();
        private final Map<ColorJugador, List<Rectangle2D>> rectPasillos = new HashMap<>();
        private final Map<ColorJugador, List<Point>> puntosBase = new HashMap<>();
        private final Map<ColorJugador, Point> puntosMeta = new HashMap<>();

        private final Map<Long, Point2D.Double> posicionesVisuales = new HashMap<>();
        private final Map<Long, FichaDTO> ultimaFichaConocida = new HashMap<>();
        private final Map<Long, Queue<Point>> rutasPendientes = new HashMap<>();
        private Timer timerAnimacion;

        private final Color GRIS_SEGURO = new Color(202, 202, 202);

        public PanelTablero() {
            setLayout(null);
            construirGeometriaTablero();
            configurarTimerAnimacion();

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    manejarClicPantalla(e.getPoint());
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
            recalcularDestinosFichas(movimiento);
            if (!timerAnimacion.isRunning()) {
                timerAnimacion.start();
            }
            repaint();
        }

        private void manejarClicPantalla(Point p) {
            if (solicitudPendiente || modelo.isPartidaFinalizada() || !modelo.esMiTurno() || timerAnimacion.isRunning()) return;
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
            Map<ColorJugador, JugadorDTO> jugadoresPorColor = new EnumMap<>(ColorJugador.class);
            for (JugadorDTO jugador : modelo.getJugadores()) {
                jugadoresPorColor.put(
                        jugador.getColor(),
                        jugador
                );
            }
            dibujarAvatarJugador(g2, 135, 110, jugadoresPorColor.get(ColorJugador.AMARILLO));
            dibujarAvatarJugador(g2, w - 215, 110, jugadoresPorColor.get(ColorJugador.AZUL));
            dibujarAvatarJugador(g2, w - 215, h - 220, jugadoresPorColor.get(ColorJugador.ROJO));
            dibujarAvatarJugador(g2, 135, h - 220, jugadoresPorColor.get(ColorJugador.VERDE));
        }

        private void dibujarAvatarJugador(Graphics2D g2, int x, int y, JugadorDTO jugador) {
            if (jugador == null) {
                return;
            }
            boolean enTurno = Objects.equals(jugador.getIdJugador(), modelo.getIdJugadorActual());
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
            ColorJugador colorTurno = ColorJugador.AMARILLO;
            boolean debeTirarDado = false;
            boolean esPrimerTiroTurno = true;

            JugadorDTO activo = obtenerJugadorActual();
            if (activo != null) colorTurno = activo.getColor();
            debeTirarDado = puedeTirar();
            esPrimerTiroTurno = !Objects.equals(modelo.getIdJugadorActual(), modelo.getIdJugadorUltimoLanzamiento());

            int dadoX = 35;
            int dadoY = 105;
            switch (colorTurno) {
                case AMARILLO:
                    dadoX = 35;
                    dadoY = 105;
                    break;
                case AZUL:
                    dadoX = w - 110;
                    dadoY = 105;
                    break;
                case ROJO:
                    dadoX = w - 110;
                    dadoY = h - 225;
                    break;
                case VERDE:
                    dadoX = 35;
                    dadoY = h - 225;
                    break;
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

            if (debeTirarDado && esPrimerTiroTurno) {
                dibujarSimboloTirar(g2, dadoX, dadoY, tam);
            } else {
                int valor = (modelo != null) ? modelo.getResultadoDado() : 5;
                dibujarPuntosDado(g2, dadoX, dadoY, tam, valor);
            }

            g2.setColor(debeTirarDado ? Color.YELLOW : Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            String textoDado = debeTirarDado ? "TIRAR" : "DADO";
            FontMetrics fmTxt = g2.getFontMetrics();
            g2.drawString(textoDado, dadoX + (tam - fmTxt.stringWidth(textoDado)) / 2, dadoY + tam + 17);

            g2.setColor(new Color(0, 0, 0, 140));
            g2.fillRoundRect(280, 702, 660, 34, 12, 12);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.drawString(lblTurno.getText() + "  |  " + lblMensaje.getText(), 295, 724);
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
                case 1:
                    puntos.add(new Point(x + c, y + c));
                    break;
                case 2:
                    puntos.add(new Point(x + izq, y + arr));
                    puntos.add(new Point(x + der, y + abj));
                    break;
                case 3:
                    puntos.add(new Point(x + izq, y + arr));
                    puntos.add(new Point(x + c, y + c));
                    puntos.add(new Point(x + der, y + abj));
                    break;
                case 4:
                    puntos.add(new Point(x + izq, y + arr));
                    puntos.add(new Point(x + der, y + arr));
                    puntos.add(new Point(x + izq, y + abj));
                    puntos.add(new Point(x + der, y + abj));
                    break;
                case 5:
                    puntos.add(new Point(x + izq, y + arr));
                    puntos.add(new Point(x + der, y + arr));
                    puntos.add(new Point(x + c, y + c));
                    puntos.add(new Point(x + izq, y + abj));
                    puntos.add(new Point(x + der, y + abj));
                    break;
                case 6:
                    puntos.add(new Point(x + izq, y + arr));
                    puntos.add(new Point(x + der, y + arr));
                    puntos.add(new Point(x + izq, y + c));
                    puntos.add(new Point(x + der, y + c));
                    puntos.add(new Point(x + izq, y + abj));
                    puntos.add(new Point(x + der, y + abj));
                    break;
                default:
                    puntos.add(new Point(x + c, y + c));
                    break;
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

        private void actualizarRutaCasillaPorCasilla(FichaDTO f, Point destinoFinal,
                                                     FichaMovidaDTO movimiento) {
            Long id = f.getIdFicha();
            FichaDTO previo = ultimaFichaConocida.put(id, f);
            if (previo == null) return;
            if (f.getEstado() == EstadoFicha.EN_BASE) {
                rutasPendientes.remove(id);
                return;
            }
            if (movimiento == null || !Objects.equals(movimiento.getIdFicha(), id)) return;
            if (previo.getEstado() != EstadoFicha.EN_TABLERO && previo.getEstado() != EstadoFicha.EN_PASILLO) return;
            Queue<Point> cola = rutasPendientes.computeIfAbsent(id, k -> new ArrayDeque<>());
            int restantes = movimiento.getValorUsado();
            int paso = previo.getPasosDados();
            if (previo.getEstado() == EstadoFicha.EN_TABLERO) {
                if (previo.getNumeroCasilla() == null) return;
                int casilla = previo.getNumeroCasilla();
                while (restantes > 0 && paso < 63) {
                    casilla = casilla % 68 + 1;
                    cola.add(centroCasilla(casilla));
                    paso++;
                    restantes--;
                }
                paso = 0;
            }
            int direccion = 1;
            while (restantes-- > 0) {
                if (paso == 8) direccion = -1;
                if (paso == 0) direccion = 1;
                paso += direccion;
                cola.add(centroPasillo(f.getColor(), paso));
            }
            cola.add(destinoFinal);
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

        private Color obtenerColorAwt(ColorJugador color) {
            if (color == null) return Color.GRAY;
            return paletaVisual.getOrDefault(color, Color.GRAY);
        }
    }
}