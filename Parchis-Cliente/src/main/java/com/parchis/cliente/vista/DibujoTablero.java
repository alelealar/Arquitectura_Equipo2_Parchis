package com.parchis.cliente.vista;

import com.parchis.comunes.dto.ConfiguracionDTO;
import javax.swing.JPanel;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dibujo adaptado del PanelTablero de VistaJuego del proyecto Parchis_code_Eq2.
 * Conserva su distribución, sus 68 casillas, bases, pasillos y avatares.
 * Solo muestra la configuración; no crea otra Partida dentro del cliente.
 */
public class DibujoTablero extends JPanel {
    private Map<Integer, Rectangle2D> rectCasillas;
    private Map<Integer, List<Rectangle2D>> rectPasillos;
    private Map<Integer, List<Point>> puntosBase;
    private Color[] colores;
    private ConfiguracionDTO config;
    private String usuario = "UsuarioA";
    private static final Color GRIS_SEGURO = new Color(202, 202, 202);

    public DibujoTablero() {
        setOpaque(false);
        rectCasillas = new HashMap<>();
        rectPasillos = new HashMap<>();
        puntosBase = new HashMap<>();
        colores = new Color[]{new Color(214, 206, 0), new Color(46, 98, 179),
                new Color(192, 18, 18), new Color(78, 138, 36)};
        construirGeometriaTablero();
    }

    public void setConfiguracion(ConfiguracionDTO config) {
        this.config = config;
        repaint();
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // El diseño original mide 1220 x 750. La escala permite verlo en esta ventana.
        g2.scale(getWidth() / 1220.0, getHeight() / 750.0);
        dibujarTablero(g2);
        dibujarJugadores(g2);
        dibujarFichasEnBases(g2);
        dibujarEstado(g2);
        g2.dispose();
    }

    private void dibujarTablero(Graphics2D g2) {
        int x = 280;
        int y = 30;
        int tamano = 660;
        int base = (int) (tamano * 0.36);
        int anchoCentro = tamano - 2 * base;
        g2.setColor(Color.WHITE);
        g2.fillRect(x, y, tamano, tamano);

        dibujarBaseEsquina(g2, x, y, base, colores[0]);
        dibujarBaseEsquina(g2, x + base + anchoCentro, y, base, colores[1]);
        dibujarBaseEsquina(g2, x + base + anchoCentro, y + base + anchoCentro, base, colores[2]);
        dibujarBaseEsquina(g2, x, y + base + anchoCentro, base, colores[3]);
        for (int i = 0; i < 4; i++) {
            pintarListaRectangulos(g2, rectPasillos.get(i), colores[i]);
        }

        for (int numero = 1; numero <= 68; numero++) {
            Rectangle2D casilla = rectCasillas.get(numero);
            Color color = obtenerColorCasilla(numero);
            g2.setColor(color);
            g2.fill(casilla);
            g2.setColor(Color.DARK_GRAY);
            g2.draw(casilla);
            if (color.equals(Color.WHITE) || color.equals(GRIS_SEGURO)) {
                g2.setColor(Color.DARK_GRAY);
            } else {
                g2.setColor(Color.WHITE);
            }
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            String texto = String.valueOf(numero);
            FontMetrics medida = g2.getFontMetrics();
            g2.drawString(texto, (int) (casilla.getCenterX() - medida.stringWidth(texto) / 2.0),
                    (int) (casilla.getCenterY() + medida.getAscent() / 2.0 - 2));
        }
        dibujarCentroMeta(g2, x + base, y + base, anchoCentro,
                colores[0], colores[1], colores[2], colores[3]);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(x, y, tamano, tamano);
        g2.setStroke(new BasicStroke(1));
    }

    private Color obtenerColorCasilla(int numero) {
        // Misma distribución visual de salidas y seguros que el tablero de Eq2.
        int ala = (numero - 1) / 17;
        int posicion = (numero - 1) % 17 + 1;
        Color[] coloresPorAla = {colores[2], colores[1], colores[0], colores[3]};
        if (posicion == 5) {
            return coloresPorAla[ala];
        }
        int seguras = 3;
        if (config != null) {
            seguras = config.getCasillasSeguras();
        }
        for (int i = 1; i <= seguras; i++) {
            int posicionSegura = (int) Math.round(i * 17.0 / (seguras + 1));
            if (posicionSegura == 5) {
                posicionSegura++;
            }
            if (posicion == posicionSegura) {
                return GRIS_SEGURO;
            }
        }
        return Color.WHITE;
    }

    private List<Point> generarPuntosBase(int x, int y, int tamano) {
        int centroX = x + tamano / 2;
        int centroY = y + tamano / 2;
        List<Point> puntos = new ArrayList<>();
        // Los cuatro primeros puntos son los del proyecto original.
        puntos.add(new Point(centroX - 32, centroY - 32));
        puntos.add(new Point(centroX + 32, centroY - 32));
        puntos.add(new Point(centroX - 32, centroY + 32));
        puntos.add(new Point(centroX + 32, centroY + 32));
        puntos.add(new Point(centroX, centroY - 32));
        puntos.add(new Point(centroX, centroY + 32));
        return puntos;
    }

    private void dibujarJugadores(Graphics2D g2) {
        // Por ahora solo está en la sala el usuario que la creó.
        dibujarAvatarJugador(g2, 135, 110, usuario, Color.ORANGE);
    }

    private void dibujarFichasEnBases(Graphics2D g2) {
        int cantidad = 4;
        if (config != null) {
            cantidad = config.getCantidadFichas();
        }
        for (int color = 0; color < 4; color++) {
            List<Point> puntos = puntosBase.get(color);
            for (int i = 0; i < cantidad; i++) {
                dibujarFichaIndividual(g2, puntos.get(i), colores[color]);
            }
        }
    }

    private void dibujarEstado(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 140));
        g2.fillRoundRect(280, 702, 660, 34, 12, 12);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        String texto = "Sala configurada · Esperando jugadores";
        FontMetrics medida = g2.getFontMetrics();
        g2.drawString(texto, 610 - medida.stringWidth(texto) / 2, 724);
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
        rectPasillos.put(0, pasilloAmarillo);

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
        rectPasillos.put(2, pasilloRojo);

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
        rectPasillos.put(3, pasilloVerde);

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
        rectPasillos.put(1, pasilloAzul);

        puntosBase.put(0, generarPuntosBase(boardX, boardY, (int) baseSize));
        puntosBase.put(1, generarPuntosBase((int) eastX, boardY, (int) baseSize));
        puntosBase.put(2, generarPuntosBase((int) eastX, (int) southY, (int) baseSize));
        puntosBase.put(3, generarPuntosBase(boardX, (int) southY, (int) baseSize));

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

    private void dibujarAvatarJugador(Graphics2D g2, int x, int y, String nombre, Color colorSprite) {
        g2.setColor(Color.BLACK);
        g2.fillRoundRect(x + 10, y + 10, 60, 55, 12, 12);
        g2.setColor(colorSprite);
        g2.fillRoundRect(x + 14, y + 14, 52, 47, 8, 8);
        g2.setColor(Color.BLACK);
        g2.fillRect(x + 25, y + 28, 8, 8);
        g2.fillRect(x + 47, y + 28, 8, 8);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(nombre, x + 40 - fm.stringWidth(nombre) / 2, y + 90);
    }

    private void dibujarFichaIndividual(Graphics2D g2, Point centro, Color color) {
        int radio = 11;

        g2.setColor(color);
        g2.fillOval(centro.x - radio, centro.y - radio, radio * 2, radio * 2);

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(centro.x - radio + 3, centro.y - radio + 3, (radio - 3) * 2, (radio - 3) * 2);
        g2.setStroke(new BasicStroke(1));

        g2.setColor(Color.BLACK);
        g2.drawOval(centro.x - radio, centro.y - radio, radio * 2, radio * 2);
    }
}
