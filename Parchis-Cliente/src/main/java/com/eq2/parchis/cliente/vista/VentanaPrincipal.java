package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlConexion;
import com.eq2.parchis.comunes.dtos.ConfiguracionPartidaDTO;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;

/** Coordina las pantallas Inicio y Configurar Partida sobre el cliente actual. */
public class VentanaPrincipal extends JFrame {
    private static final String INICIO = "inicio";
    private static final String CONFIGURACION = "configuracion";

    private final IControlConexion control;
    private final VistaSala vistaSala;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final VistaInicio vistaInicio;
    private final VistaConfiguracion vistaConfiguracion;

    public VentanaPrincipal(IControlConexion control, VistaSala vistaSala) {
        this.control = control;
        this.vistaSala = vistaSala;
        setTitle("Parchís");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        contenido.setPreferredSize(new Dimension(900, 510));
        vistaInicio = new VistaInicio(this);
        vistaConfiguracion = new VistaConfiguracion();
        contenido.add(vistaInicio, INICIO);
        contenido.add(vistaConfiguracion, CONFIGURACION);
        setContentPane(contenido);

        vistaConfiguracion.setUsuario(vistaInicio.getUsuario());
        vistaConfiguracion.addCancelarListener(e -> mostrarInicio());
        vistaConfiguracion.addCrearListener(e -> crearPartida());
        vistaSala.setAccionVolverInicio(this::volverDesdeSala);

        pack();
        setLocationRelativeTo(null);
        mostrarInicio();
    }

    public void mostrarInicio() {
        vistaConfiguracion.limpiar();
        tarjetas.show(contenido, INICIO);
        setVisible(true);
    }

    public void mostrarConfiguracion() {
        vistaConfiguracion.setUsuario(vistaInicio.getUsuario());
        vistaConfiguracion.limpiar();
        tarjetas.show(contenido, CONFIGURACION);
    }

    public void unirse() {
        setVisible(false);
        vistaSala.mostrarConexionParaUnirse();
        vistaSala.setVisible(true);
    }

    public void cambiarUsuario(String nombre) {
        vistaInicio.setUsuario(nombre);
        vistaConfiguracion.setUsuario(nombre);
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
        vistaSala.prepararCreacion(jugador, host, puerto);
        setVisible(false);
        vistaSala.setVisible(true);
        control.crearPartida(jugador, host, puerto, configuracion);
    }

    private void volverDesdeSala() {
        control.cancelarCreacion();
        vistaSala.setVisible(false);
        mostrarInicio();
    }
}
