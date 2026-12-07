package com.eq2.parchis.cliente.control;

import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.eventos.ConfirmarInicioCommand;

import java.util.Objects;

public class ControlInicioPartida implements IControlInicioPartida {

    private final IModeloCliente modelo;
    private final IBusEventos bus;

    public ControlInicioPartida(IModeloCliente modelo, IBusEventos bus) {
        this.modelo = Objects.requireNonNull(modelo);
        this.bus = Objects.requireNonNull(bus);
    }

    @Override
    public void confirmarInicio(boolean listo) {
        Long idJugador = modelo.getIdJugadorLocal();
        if (idJugador == null) {
            return;
        }
        bus.publicar(new ConfirmarInicioCommand(modelo.getIdPartida(), idJugador, listo));
    }

    @Override
    public Long getIdJugadorLocal() {
        return modelo.getIdJugadorLocal();
    }
}