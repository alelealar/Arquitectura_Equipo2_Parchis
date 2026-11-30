package com.parchis.cliente.control;

import com.parchis.comunes.bus.ISubscriptor;
import com.parchis.comunes.eventos.*;
import com.parchis.cliente.modelo.IModeloCliente;
import javax.swing.SwingUtilities;

/** Recibe respuestas del servidor y actualiza el modelo del cliente. */
public class ManejadorEventosCliente implements ISubscriptor {
    private IModeloCliente modelo;

    public ManejadorEventosCliente(IModeloCliente modelo) {
        this.modelo = modelo;
    }

    @Override
    public void onEvent(final EventoBase evento) {
        if (!(evento instanceof PartidaConfiguradaEvent)
                && !(evento instanceof PartidaEliminadaEvent)
                && !(evento instanceof ErrorConfiguracionEvent)) {
            return;
        }
        // Las pantallas de Swing se actualizan en su propio hilo.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (evento instanceof PartidaConfiguradaEvent) {
                    manejar((PartidaConfiguradaEvent) evento);
                } else if (evento instanceof PartidaEliminadaEvent) {
                    manejar((PartidaEliminadaEvent) evento);
                } else if (evento instanceof ErrorConfiguracionEvent) {
                    manejar((ErrorConfiguracionEvent) evento);
                }
            }
        });
    }

    public void manejar(PartidaConfiguradaEvent evento) {
        modelo.guardarDatosSalaConfigurada(evento.getIdPartida(),
                evento.getInfoConexion(), evento.getConfiguracion());
    }

    public void manejar(PartidaEliminadaEvent evento) {
        if (evento.getIdPartida().equals(modelo.getIdPartida())) {
            modelo.limpiarPartidaConfigurada();
        }
    }

    public void manejar(ErrorConfiguracionEvent evento) {
        modelo.guardarErrorConfiguracion(evento.getMensajeError());
    }
}
