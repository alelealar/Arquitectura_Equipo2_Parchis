import com.parchis.cliente.control.ControlConfiguracion;
import com.parchis.cliente.modelo.ModeloCliente;
import com.parchis.cliente.red.ConexionCliente;
import com.parchis.cliente.vista.*;
import com.parchis.servidor.red.ServidorTCP;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

/** Recorre las pantallas como lo haría el usuario y guarda sus vistas previas. */
public class PruebaPantallas {
    private static ModeloCliente modelo;
    private static VentanaPrincipal ventana;
    private static int comprobaciones;

    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        final ServidorTCP servidor = new ServidorTCP("127.0.0.1", 0);
        Thread hilo = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    servidor.atender();
                } catch (Exception ex) {
                    throw new RuntimeException(ex);
                }
            }
        });
        hilo.setDaemon(true);
        hilo.start();
        modelo = new ModeloCliente();
        final ConexionCliente conexion = new ConexionCliente("127.0.0.1", servidor.getPuerto(), modelo);
        try {
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    ControlConfiguracion control = new ControlConfiguracion(modelo, conexion.getBus());
                    ventana = new VentanaPrincipal(control, modelo);
                    ventana.setVisible(true);
                    guardar("01-inicio.png");
                    buscarBoton(ventana.getContentPane(), "Crear Partida").doClick();
                    guardar("02-configuracion.png");
                    buscarBoton(ventana.getContentPane(), "Cancelar").doClick();
                    VistaInicio inicio = (VistaInicio) buscarComponente(ventana.getContentPane(), VistaInicio.class);
                    comprobar(inicio.isShowing(), "Cancelar regresa a inicio");
                    buscarBoton(ventana.getContentPane(), "Crear Partida").doClick();
                    VistaConfiguracion formulario = (VistaConfiguracion) buscarComponente(ventana.getContentPane(), VistaConfiguracion.class);
                    comprobar(formulario.isShowing(), "Crear abre formulario");
                    comprobar(formulario.getCantidadFichas() == 4 && formulario.getCasillasSeguras() == 3
                            && formulario.getNumDadoSalida() == 5, "Valores iniciales");
                    JTextField nombre = (JTextField) buscarComponente(formulario, JTextField.class);
                    nombre.setText("Sala de Prueba");
                    SelectorNumero fichas = (SelectorNumero) buscarComponente(formulario, SelectorNumero.class);
                    for (int i = 0; i < 10; i++) {
                        buscarBoton(fichas, "+").doClick(0);
                    }
                    comprobar(fichas.getValor() == 6, "Sumar respeta máximo");
                    for (int i = 0; i < 10; i++) {
                        buscarBoton(fichas, "−").doClick(0);
                    }
                    comprobar(fichas.getValor() == 3, "Restar respeta mínimo");
                    buscarBoton(fichas, "+").doClick(0);
                    guardar("02-configuracion.png");
                    buscarBoton(formulario, "Crear Partida").doClick();
                }
            });
            esperarSala(true);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    comprobar(ventana.getGlassPane().isVisible(), "Aviso de éxito visible");
                    comprobar(!modelo.isMostrarTablero(), "Espera OK antes de mostrar tablero");
                    guardar("03-exito.png");
                    buscarBoton((Container) ventana.getGlassPane(), "OK").doClick();
                    comprobar(modelo.isMostrarTablero(), "OK muestra tablero");
                    comprobar(!ventana.getGlassPane().isVisible(), "OK cierra aviso");
                    guardar("04-tablero.png");
                    buscarBoton(ventana.getContentPane(), "Borrar partida y configurar otra").doClick();
                }
            });
            esperarSala(false);
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    VistaConfiguracion formulario = (VistaConfiguracion) buscarComponente(ventana.getContentPane(), VistaConfiguracion.class);
                    comprobar(formulario.isShowing(), "Borrar vuelve al formulario");
                    comprobar(formulario.getNombreSala().isEmpty(), "Nombre limpio");
                    comprobar(formulario.getCantidadFichas() == 4 && formulario.getCasillasSeguras() == 3
                            && formulario.getNumDadoSalida() == 5, "Valores restaurados");
                    comprobar(!ventana.getGlassPane().isVisible(), "Sin aviso después de borrar");
                }
            });
            System.out.println("OK: " + comprobaciones + " comprobaciones de pantallas. Imágenes en build/vistas/.");
        } finally {
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    if (ventana != null) {
                        ventana.dispose();
                    }
                }
            });
            conexion.close();
            servidor.close();
        }
    }

    private static void esperarSala(final boolean creada) throws Exception {
        for (int intento = 0; intento < 500; intento++) {
            final boolean[] listo = new boolean[1];
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    listo[0] = (modelo.getIdPartida() != null) == creada && !modelo.isPendiente();
                }
            });
            if (listo[0]) {
                return;
            }
            Thread.sleep(10);
        }
        throw new AssertionError("No llegó la respuesta del servidor.");
    }

    private static void comprobar(boolean cumple, String mensaje) {
        comprobaciones++;
        if (!cumple) {
            throw new AssertionError(mensaje);
        }
    }

    private static Component buscarComponente(Container contenedor, Class<?> tipo) {
        for (Component componente : contenedor.getComponents()) {
            if (tipo.isInstance(componente)) {
                return componente;
            }
            if (componente instanceof Container) {
                Component encontrado = buscarComponente((Container) componente, tipo);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }

    private static JButton buscarBoton(Container contenedor, String texto) {
        for (Component componente : contenedor.getComponents()) {
            if (componente instanceof JButton) {
                JButton boton = (JButton) componente;
                if (boton.getText().equals(texto) && boton.isShowing()) {
                    return boton;
                }
            }
            if (componente instanceof Container) {
                JButton encontrado = buscarBoton((Container) componente, texto);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }

    private static void guardar(String nombre) {
        try {
            File carpeta = new File("build/vistas");
            carpeta.mkdirs();
            JRootPane contenido = ventana.getRootPane();
            contenido.validate();
            BufferedImage imagen = new BufferedImage(contenido.getWidth(), contenido.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D dibujo = imagen.createGraphics();
            contenido.printAll(dibujo);
            dibujo.dispose();
            ImageIO.write(imagen, "png", new File(carpeta, nombre));
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }
}
