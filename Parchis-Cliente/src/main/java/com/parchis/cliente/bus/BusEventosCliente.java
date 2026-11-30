package com.parchis.cliente.bus;

import com.parchis.comunes.bus.BusEventosAsincrono;

public class BusEventosCliente extends BusEventosAsincrono {
    public BusEventosCliente() {
        super("bus-cliente");
    }
}
