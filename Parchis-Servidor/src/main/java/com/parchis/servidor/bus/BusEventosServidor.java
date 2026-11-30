package com.parchis.servidor.bus;

import com.parchis.comunes.bus.BusEventosAsincrono;

public class BusEventosServidor extends BusEventosAsincrono {
    public BusEventosServidor() {
        super("bus-servidor");
    }
}
