package com.eq2.parchis.cliente.vista;

import com.eq2.parchis.cliente.control.IControlPartida;
import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.cliente.modelo.IObservador;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;

import java.util.Objects;

/**
 * Cambia de pantalla según el modelo: al iniciar la partida cierra la sala
 * y abre la vista de juego.
 */
public class NavegadorVistas implements IObservador {

    private final IModeloCliente modelo;
    private final IControlPartida controlPartida;
    private final VistaSala vistaSala;

    public NavegadorVistas(IModeloCliente modelo, IControlPartida controlPartida, VistaSala vistaSala) {
        this.modelo = Objects.requireNonNull(modelo);
        this.controlPartida = Objects.requireNonNull(controlPartida);
        this.vistaSala = Objects.requireNonNull(vistaSala);
        modelo.agregarObserver(this);
    }

    @Override
    public void actualizar(TipoActualizacionModelo tipo) {
        if (tipo != TipoActualizacionModelo.PARTIDA_INICIADA) {
            return;
        }
        modelo.eliminarObserver(this);
        // Pantalla de juego provisional, todavía sin tablero.
        new VistaPartida(controlPartida, modelo).setVisible(true);
        vistaSala.cerrar();
    }
}
