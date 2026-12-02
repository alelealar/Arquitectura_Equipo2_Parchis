package com.eq2.parchis.comunes.eventos;

/**
 * Evento que nace en el servidor y viaja a uno o a todos los clientes.
 * ProxyServidor se suscribe a este tipo para enviarlo por el socket.
 */
public abstract class EventoDeServidor extends Evento {
    private static final long serialVersionUID = 1L;
}
