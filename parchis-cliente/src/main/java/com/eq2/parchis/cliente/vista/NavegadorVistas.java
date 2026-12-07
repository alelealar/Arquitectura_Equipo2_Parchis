package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlConexion;
import com.eq2.parchis.cliente.control.IControlConfigurarUsuario;
import com.eq2.parchis.cliente.control.IControlInicioPartida;
import com.eq2.parchis.cliente.control.IControlPartida;
import com.eq2.parchis.cliente.modelo.EstadoConexion;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.IObservador;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class NavegadorVistas implements IObservador {

    private final IModeloCliente modelo;
    private final IControlPartida controlPartida;
    private final VistaSala vistaSala;
    private IControlConexion controlConexion;
    private IControlInicioPartida controlInicioPartida;
    private IControlConfigurarUsuario controlConfigurarUsuario;
    private VistaJuego vistaJuego;

    public NavegadorVistas(IModeloCliente modelo, IControlPartida controlPartida) {
        this(modelo, controlPartida, null, null, null);
    }

    public NavegadorVistas(IModeloCliente modelo, IControlPartida controlPartida, VistaSala vistaSala) {
        this(modelo, controlPartida, vistaSala, null, null);
    }

    public NavegadorVistas(IModeloCliente modelo,
                           IControlPartida controlPartida,
                           IControlConexion controlConexion,
                           IControlInicioPartida controlInicioPartida) {
        this(modelo, controlPartida, null, controlConexion, controlInicioPartida);
    }

    public NavegadorVistas(IModeloCliente modelo,
                           IControlPartida controlPartida,
                           VistaSala vistaSala,
                           IControlConexion controlConexion,
                           IControlInicioPartida controlInicioPartida) {
        this.modelo = Objects.requireNonNull(modelo);
        this.controlPartida = Objects.requireNonNull(controlPartida);
        this.vistaSala = vistaSala;
        this.controlConexion = controlConexion;
        this.controlInicioPartida = controlInicioPartida;

        this.modelo.agregarObserver(this);
        evaluarNavegacion(null);
    }

    public VistaSala getVistaSala() {
        return vistaSala;
    }

    public VistaJuego obtenerVistaJuego() {
        if (vistaJuego == null) {
            vistaJuego = new VistaJuego(controlPartida, modelo, controlConexion);
        } else if (controlConexion != null) {
            vistaJuego.setControlConexion(controlConexion);
        }
        vistaJuego.setControlConfigurarUsuario(controlConfigurarUsuario);
        return vistaJuego;
    }

    public void mostrarVistaJuego() {
        VistaJuego juego = obtenerVistaJuego();
        ocultarVistaSala();

        if (!juego.isVisible()) {
            juego.setVisible(true);
        }
        juego.toFront();
        juego.revalidate();
        juego.repaint();
    }

    public void setControlConexion(IControlConexion controlConexion) {
        this.controlConexion = controlConexion;
        if (vistaJuego != null && controlConexion != null) {
            vistaJuego.setControlConexion(controlConexion);
        }
    }

    public void setControlInicioPartida(IControlInicioPartida controlInicioPartida) {
        this.controlInicioPartida = controlInicioPartida;
    }

    public IControlInicioPartida getControlInicioPartida() {
        return controlInicioPartida;
    }

    public void setControlConfigurarUsuario(IControlConfigurarUsuario controlConfigurarUsuario) {
        this.controlConfigurarUsuario = controlConfigurarUsuario;
        if (vistaJuego != null) {
            vistaJuego.setControlConfigurarUsuario(controlConfigurarUsuario);
        }
    }

    @Override
    public void actualizar(TipoActualizacionModelo tipo) {
        if (SwingUtilities.isEventDispatchThread()) {
            evaluarNavegacion(tipo);
        } else {
            SwingUtilities.invokeLater(() -> evaluarNavegacion(tipo));
        }
    }

    private void evaluarNavegacion(TipoActualizacionModelo tipo) {
        ocultarVistaSala();

        EstadoConexion estado = modelo.getEstadoConexion();
        boolean admitidoOEnJuego = estado == EstadoConexion.EN_SALA
                || estado == EstadoConexion.EN_PARTIDA
                || tipo == TipoActualizacionModelo.SALA_ACTUALIZADA
                || tipo == TipoActualizacionModelo.PARTIDA_INICIADA;

        if (admitidoOEnJuego) {
            mostrarVistaJuego();
            if (vistaJuego != null && tipo != null) {
                vistaJuego.actualizar(tipo);
            }
        } else if (vistaJuego != null) {
            vistaJuego.actualizar(tipo);
        }
    }

    private void ocultarVistaSala() {
        if (vistaSala == null) {
            return;
        }
        if (vistaSala instanceof Window wSala) {
            wSala.setVisible(false);
            wSala.dispose();
        } else {
            Window wPadre = SwingUtilities.getWindowAncestor(vistaSala);
            if (wPadre != null && wPadre != vistaJuego) {
                wPadre.setVisible(false);
                wPadre.dispose();
            }
            vistaSala.setVisible(false);
        }
    }
}