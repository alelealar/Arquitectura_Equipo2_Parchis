package com.eq2.parchis.comunes.bus;

import com.eq2.parchis.comunes.eventos.Evento;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implementación común del bus de eventos (publicar/suscribir por tipo).
 * La entrega es síncrona, en el hilo de quien publica. Un suscriptor a un tipo
 * también recibe los subtipos de ese evento.
 */
public abstract class BusEventosBase implements IBusEventos {

    private final Map<Class<? extends Evento>, List<ISubscriptor>> suscriptores = new ConcurrentHashMap<>();

    @Override
    public void suscribir(Class<? extends Evento> tipo, ISubscriptor subscriptor) {
        Objects.requireNonNull(tipo, "tipo");
        Objects.requireNonNull(subscriptor, "subscriptor");
        List<ISubscriptor> lista = suscriptores.computeIfAbsent(tipo, t -> new CopyOnWriteArrayList<>());
        if (!lista.contains(subscriptor)) {
            lista.add(subscriptor);
        }
    }

    @Override
    public void desuscribir(Class<? extends Evento> tipo, ISubscriptor subscriptor) {
        List<ISubscriptor> lista = suscriptores.get(tipo);
        if (lista != null) {
            lista.remove(subscriptor);
        }
    }

    @Override
    public void publicar(Evento evento) {
        Objects.requireNonNull(evento, "evento");
        for (ISubscriptor subscriptor : destinatarios(evento.getClass())) {
            try {
                subscriptor.manejar(evento);
            } catch (RuntimeException e) {
                // Un suscriptor con error no debe impedir la entrega a los demás
                System.err.println(getClass().getSimpleName() + ": error al entregar "
                        + evento + " a " + subscriptor + ": " + e);
            }
        }
    }

    private Set<ISubscriptor> destinatarios(Class<?> tipo) {
        Set<ISubscriptor> resultado = new LinkedHashSet<>();
        for (Class<?> c = tipo; c != null && Evento.class.isAssignableFrom(c); c = c.getSuperclass()) {
            List<ISubscriptor> lista = suscriptores.get(c);
            if (lista != null) {
                resultado.addAll(lista);
            }
        }
        return resultado;
    }
}
