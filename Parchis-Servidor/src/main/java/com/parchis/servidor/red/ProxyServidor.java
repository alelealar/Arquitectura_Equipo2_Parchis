package com.parchis.servidor.red;

import com.parchis.comunes.bus.IBusEventos;
import com.parchis.comunes.bus.ISubscriptor;
import com.parchis.comunes.eventos.*;
import com.parchis.comunes.red.ClienteSocket;
import com.parchis.comunes.red.CodecEventos;

/** Convierte los eventos y los entrega al socket o al bus local. */
public class ProxyServidor implements ISubscriptor {
    private IBusEventos bus;
    private ClienteSocket socket;

    public ProxyServidor(IBusEventos bus, ClienteSocket socket) {
        this.bus = bus;
        this.socket = socket;
    }

    @Override
    public void onEvent(EventoBase evento) {
        if (evento instanceof PartidaConfiguradaEvent || evento instanceof PartidaEliminadaEvent || evento instanceof ErrorConfiguracionEvent) {
            socket.enviarRespuestaTCP(serializar(evento));
        }
    }

    public String serializar(EventoBase evento) {
        return CodecEventos.serializar(evento);
    }

    public EventoBase deserializar(String trama) {
        return CodecEventos.deserializar(trama);
    }

    public void recibirTramaTCP(String trama) {
        try {
            EventoBase evento = deserializar(trama);
            if (!(evento instanceof ConfigurarPartidaEvent || evento instanceof EliminarPartidaEvent)) {
                throw new IllegalArgumentException("Tipo de mensaje inesperado.");
            }
            bus.publicar(evento);
        } catch (IllegalArgumentException ex) {
            bus.publicar(new ErrorConfiguracionEvent(ex.getMessage()));
        }
    }
}
