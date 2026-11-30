package com.parchis.comunes.bus;

import com.parchis.comunes.eventos.EventoBase;
public interface IBusEventos extends AutoCloseable {
    void suscribir(ISubscriptor subscriptor);
    void desuscribir(ISubscriptor subscriptor);
    void publicar(EventoBase evento);
    @Override void close();
}
