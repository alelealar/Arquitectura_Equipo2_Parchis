package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlPartida;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.IObservador;
import com.eq2.parchis.cliente.modelo.ModeloCliente;
import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.dtos.FichaMovidaDTO;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

/**
 * Panel provisional de fichas: un botón por cada ficha que el jugador puede mover
 * y la posición de todas las fichas en texto.
 */
public class PanelFichas extends JPanel implements IObservador {

    private final IControlPartida controlador;
    private final IModeloCliente modelo;

    // Dos botones por fila, para que todos quepan en el ancho de la ventana.
    private final JPanel panelBotones = new JPanel(new GridLayout(0, 2, 5, 5));
    private final JLabel lblUltimoMovimiento = new JLabel(" ");
    private final JTextArea txtPosiciones = new JTextArea(5, 30);

    public PanelFichas(IControlPartida controlador, IModeloCliente modelo) {
        super(new BorderLayout(5, 5));
        this.controlador = Objects.requireNonNull(controlador);
        this.modelo = Objects.requireNonNull(modelo);

        setBorder(BorderFactory.createTitledBorder("Fichas"));
        txtPosiciones.setEditable(false);

        JPanel superior = new JPanel(new BorderLayout());
        superior.add(panelBotones, BorderLayout.CENTER);
        superior.add(lblUltimoMovimiento, BorderLayout.SOUTH);
        add(superior, BorderLayout.NORTH);
        add(new JScrollPane(txtPosiciones), BorderLayout.CENTER);

        modelo.agregarObserver(this);
        refrescar();
    }

    @Override
    public void actualizar(TipoActualizacionModelo tipo) {
        refrescar();
        if (tipo == TipoActualizacionModelo.MOVIMIENTO_RECHAZADO) {
            mostrarRechazo();
        }
    }

    private void refrescar() {
        mostrarBotones();
        mostrarUltimoMovimiento();
        mostrarPosiciones();
        revalidate();
        repaint();
    }

    // Solo el jugador en turno ve botones, y solo de fichas fuera de la base.
    private void mostrarBotones() {
        panelBotones.removeAll();
        if (modelo.isPartidaFinalizada() || !modelo.esMiTurno()) {
            return;
        }
        boolean hayBono = (modelo instanceof ModeloCliente mc)
                && mc.isBonoPendiente()
                && mc.getValorBono() != null;

        for (FichaDTO ficha : modelo.getFichasMovibles()) {
            if (ficha.getEstado() == EstadoFicha.EN_BASE) {
                continue;
            }
            String etiqueta;
            if (hayBono) {
                etiqueta = "Bono +" + ((ModeloCliente) modelo).getValorBono()
                        + " en ficha " + ficha.getIdFicha()
                        + " (" + describir(ficha) + ")";
            } else {
                etiqueta = "Mover ficha " + ficha.getIdFicha()
                        + " (" + describir(ficha) + ")";
            }
            JButton boton = new JButton(etiqueta);
            boton.addActionListener(e -> controlador.solicitarMoverFicha(ficha.getIdFicha()));
            panelBotones.add(boton);
        }
    }

    // El motivo se ve en rojo hasta la siguiente actualización.
    private void mostrarRechazo() {
        lblUltimoMovimiento.setForeground(Color.RED);
        lblUltimoMovimiento.setText("No se pudo mover: " + modelo.getUltimoError());
    }

    private void mostrarUltimoMovimiento() {
        lblUltimoMovimiento.setForeground(UIManager.getColor("Label.foreground"));
        FichaMovidaDTO movimiento = modelo.getUltimoMovimiento();
        if (movimiento == null) {
            lblUltimoMovimiento.setText(" ");
            return;
        }
        String base = "Jugador " + movimiento.getIdJugador() + " movió la ficha " + movimiento.getIdFicha() + " " + movimiento.getValorUsado() + " casillas.";

        if (movimiento.isHuboCaptura()) {
            base += " Capturó ficha " + movimiento.getIdFichaCapturada() + " (a su base).";
        }
        if (movimiento.isBonoPendiente() && movimiento.getValorBono() != null) {
            base += " Bono de " + movimiento.getValorBono() + ": elige ficha.";
        } else if (movimiento.isBonoPerdido()) {
            base += " Bono de " + movimiento.getValorBono() + " perdido (sin movimiento válido).";
        }
        lblUltimoMovimiento.setText(base);
    }

    private void mostrarPosiciones() {
        StringBuilder texto = new StringBuilder();
        for (FichaDTO ficha : modelo.getFichas()) {
            texto.append("Ficha ").append(ficha.getIdFicha())
                    .append(" (").append(ficha.getColor()).append("): ")
                    .append(describir(ficha)).append('\n');
        }
        txtPosiciones.setText(texto.toString());
    }

    private static String describir(FichaDTO ficha) {
        return switch (ficha.getEstado()) {
            case EN_BASE -> "en la base";
            case EN_TABLERO -> "casilla " + ficha.getNumeroCasilla();
            case EN_PASILLO -> "pasillo " + ficha.getPasosDados() + " de 7";
            case EN_META -> "en la meta";
        };
    }
}
