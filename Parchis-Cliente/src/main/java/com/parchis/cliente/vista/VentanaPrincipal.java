package com.parchis.cliente.vista;

import com.parchis.cliente.control.ControlConfiguracion;
import com.parchis.cliente.modelo.IModeloCliente;
import com.parchis.cliente.modelo.IObservador;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VentanaPrincipal extends JFrame implements IObservador {
    private IModeloCliente modelo;
    private CardLayout tarjetas;
    private JPanel contenido;
    private VistaInicio vistaInicio;
    private VistaConfiguracion vistaConfiguracion;
    private VistaTablero vistaTablero;
    private boolean tamanoTablero;
    private AvisoExito avisoExito;
    private String idAvisoMostrado;
    private boolean enInicio;

    public VentanaPrincipal(ControlConfiguracion control, IModeloCliente modelo) {
        this.modelo = modelo;
        configurarVentana();
        inicializarComponentes(control);
        modelo.agregarObservador(this);
        mostrarInicio();
    }

    private void configurarVentana() {
        setTitle("Parchís - Configurar partida");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
    }

    private void inicializarComponentes(ControlConfiguracion control) {
        tarjetas = new CardLayout();
        contenido = new JPanel(tarjetas);
        contenido.setPreferredSize(new Dimension(900, 510));
        vistaInicio = new VistaInicio(this);
        vistaConfiguracion = new VistaConfiguracion(control, modelo);
        vistaTablero = new VistaTablero(control, modelo);
        contenido.add(vistaInicio, "inicio");
        contenido.add(vistaConfiguracion, "configuracion");
        contenido.add(vistaTablero, "tablero");
        setContentPane(contenido);
        vistaConfiguracion.addCancelarListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarInicio();
            }
        });
        avisoExito = new AvisoExito();
        avisoExito.addOKListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                avisoExito.setVisible(false);
                vistaConfiguracion.presionarOK();
            }
        });
        setGlassPane(avisoExito);
        pack();
        setLocationRelativeTo(null);
    }

    public void mostrarInicio() {
        enInicio = true;
        avisoExito.setVisible(false);
        tarjetas.show(contenido, "inicio");
    }

    public void mostrarConfiguracion() {
        enInicio = false;
        vistaConfiguracion.mostrarFormularioConfiguracion(4, 3, 5);
        if (modelo.isError()) {
            modelo.limpiarPartidaConfigurada();
        }
        tarjetas.show(contenido, "configuracion");
        actualizar();
    }

    public void cambiarUsuario(String nombre) {
        vistaInicio.setUsuario(nombre);
        vistaConfiguracion.setUsuario(nombre);
        vistaTablero.setUsuario(nombre);
    }

    private void ajustarTamano(boolean mostrarTablero) {
        if (tamanoTablero == mostrarTablero) {
            return;
        }
        tamanoTablero = mostrarTablero;
        if (mostrarTablero) {
            Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
            double escala = Math.min(1.0, Math.min((pantalla.width - 60) / 1220.0,
                    (pantalla.height - 110) / 750.0));
            contenido.setPreferredSize(new Dimension((int) (1220 * escala), (int) (750 * escala)));
        } else {
            contenido.setPreferredSize(new Dimension(900, 510));
        }
        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void actualizar() {
        if (enInicio) {
            return;
        }
        ajustarTamano(modelo.isMostrarTablero());
        if (modelo.isMostrarTablero()) {
            avisoExito.setVisible(false);
            tarjetas.show(contenido, "tablero");
        } else {
            tarjetas.show(contenido, "configuracion");
        }
        if (modelo.getIdPartida() == null) {
            idAvisoMostrado = null;
            avisoExito.setVisible(false);
        } else if (!modelo.isMostrarTablero() && !modelo.isError()
                && !modelo.getIdPartida().equals(idAvisoMostrado)) {
            idAvisoMostrado = modelo.getIdPartida();
            avisoExito.setVisible(true);
            avisoExito.enfocarBoton();
        }
    }
}
