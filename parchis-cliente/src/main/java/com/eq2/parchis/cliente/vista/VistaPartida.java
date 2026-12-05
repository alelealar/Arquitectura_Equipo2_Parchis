package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlPartida;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.IObservador;


import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;
import com.eq2.parchis.comunes.dtos.FichaDTO;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla de juego provisional: muestra el turno, el dado y un registro de eventos.
 */
public class VistaPartida extends JFrame implements IObservador {

    private final IControlPartida controlador;
    private final IModeloCliente modelo;

    private JLabel lblJugadorLocal;
    private JLabel lblJugadorActual;
    private JLabel lblResultadoDado;
    private JButton btnLanzarDado;
    private JTextArea txtRegistro;

    public VistaPartida(
            IControlPartida controlador,
            IModeloCliente modelo) {

        this.controlador = controlador;
        this.modelo = modelo;

        inicializarComponentes();
        agregarPanelFichas();

        modelo.agregarObserver(this);

        actualizarVista();
    }

    private void inicializarComponentes() {

        setTitle("Parchís - Partida");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JPanel panelInformacion = new JPanel(new GridLayout(4, 1, 5, 5));

        lblJugadorLocal = new JLabel();
        lblJugadorActual = new JLabel();
        lblResultadoDado = new JLabel();

        btnLanzarDado = new JButton("Lanzar dado");
        btnLanzarDado.addActionListener(e -> controlador.solicitarLanzarDado());

        panelInformacion.add(lblJugadorLocal);
        panelInformacion.add(lblJugadorActual);
        panelInformacion.add(lblResultadoDado);
        panelInformacion.add(btnLanzarDado);

        txtRegistro = new JTextArea();
        txtRegistro.setEditable(false);
        txtRegistro.setLineWrap(true);
        txtRegistro.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtRegistro);

        scroll.setBorder(BorderFactory.createTitledBorder("Registro de eventos"));

        panelPrincipal.add(panelInformacion, BorderLayout.NORTH);
        panelPrincipal.add(scroll, BorderLayout.CENTER);
        setContentPane(panelPrincipal);
    }

    // Agrega el panel para elegir y ver las fichas, y agranda la ventana para que quepa.
    private void agregarPanelFichas() {
        getContentPane().add(new PanelFichas(controlador, modelo), BorderLayout.SOUTH);
        setSize(560, 600);
        setLocationRelativeTo(null);
    }

    @Override
    public void actualizar(TipoActualizacionModelo tipo) {

        switch (tipo) {

            case DADO_LANZADO -> {
                registrar("Jugador " + modelo.getIdJugadorUltimoLanzamiento() + " lanzó el dado: " + modelo.getResultadoDado());
                registrar("Fichas movibles: " + modelo.getFichasMovibles().size());
                for (FichaDTO ficha : modelo.getFichasMovibles()) {
                    registrar("  Ficha disponible: " + ficha.getIdFicha());
                }
            }

            case TURNO_CAMBIADO -> {
                registrar("Cambio de turno. Jugador actual: " + modelo.getIdJugadorActual());
            }

            case PENALIZACION -> {
                registrar("Penalización por tres seises consecutivos.");
            }

            case LANZAMIENTO_RECHAZADO -> {
                registrar("Solicitud rechazada: " + modelo.getUltimoError());
            }

            case FICHA_MOVIDA -> {
                FichaMovidaDTO mov = modelo.getUltimoMovimiento();
                if (mov != null) {
                    registrar("Jugador " + mov.getIdJugador() + " movió ficha "
                            + mov.getIdFicha() + " (" + mov.getValorUsado() + " casillas).");
                    if (mov.isHuboCaptura()) {
                        registrar("  Captura: ficha rival " + mov.getIdFichaCapturada() + " regresa a su base.");
                    }
                    if (mov.isBonoPendiente() && mov.getValorBono() != null) {
                        registrar("  Bono de " + mov.getValorBono() + " disponible: selecciona ficha.");
                    } else if (mov.isBonoPerdido()) {
                        registrar("  Bono de " + mov.getValorBono() + " perdido por no tener movimiento válido.");
                    }
                }
            }

            case MOVIMIENTO_RECHAZADO -> {
                registrar("Movimiento rechazado: " + modelo.getUltimoError());
            }
        }
        actualizarVista();
    }

    private void actualizarVista() {
        lblJugadorLocal.setText("Jugador local: " + modelo.getIdJugadorLocal());
        lblJugadorActual.setText("Jugador en turno: " + modelo.getIdJugadorActual());
        lblResultadoDado.setText("Resultado del dado: " + modelo.getResultadoDado());
    }

    private void registrar(String mensaje) {
        txtRegistro.append(mensaje + "\n");
        txtRegistro.setCaretPosition(txtRegistro.getDocument().getLength());
    }
}
