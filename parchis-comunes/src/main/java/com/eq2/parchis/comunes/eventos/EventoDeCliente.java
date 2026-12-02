package com.eq2.parchis.comunes.eventos;

/**
 * Evento que nace en un cliente y viaja al servidor (Ej Una solicitud).
 * ProxyCliente se suscribe a este tipo para enviarlo por el socket.
 */
public abstract class EventoDeCliente extends Evento {
    private static final long serialVersionUID = 1L;
}
