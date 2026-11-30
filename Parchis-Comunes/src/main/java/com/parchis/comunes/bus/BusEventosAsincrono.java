package com.parchis.comunes.bus;

import com.parchis.comunes.eventos.EventoBase;
import java.util.ArrayList;
import java.util.LinkedList;

/** Reparte los eventos en orden, en un hilo separado de la pantalla. */
public class BusEventosAsincrono implements IBusEventos {
    private ArrayList<ISubscriptor> subscriptores;
    private LinkedList<EventoBase> eventosPendientes;
    private Thread hilo;
    private boolean cerrado;

    public BusEventosAsincrono(String nombre) {
        subscriptores = new ArrayList<>();
        eventosPendientes = new LinkedList<>();
        cerrado = false;

        hilo = new Thread(new Runnable() {
            @Override
            public void run() {
                atenderEventos();
            }
        }, nombre);
        hilo.setDaemon(true);
        hilo.start();
    }

    @Override
    public synchronized void suscribir(ISubscriptor subscriptor) {
        if (!subscriptores.contains(subscriptor)) {
            subscriptores.add(subscriptor);
        }
    }

    @Override
    public synchronized void desuscribir(ISubscriptor subscriptor) {
        subscriptores.remove(subscriptor);
    }

    @Override
    public synchronized void publicar(EventoBase evento) {
        if (!cerrado) {
            eventosPendientes.add(evento);
            notifyAll();
        }
    }

    private void atenderEventos() {
        while (true) {
            EventoBase evento;
            ArrayList<ISubscriptor> destinatarios;

            // Espera hasta que haya un evento o se cierre la conexión.
            synchronized (this) {
                while (eventosPendientes.isEmpty() && !cerrado) {
                    try {
                        wait();
                    } catch (InterruptedException ex) {
                        return;
                    }
                }
                if (cerrado) {
                    return;
                }
                evento = eventosPendientes.removeFirst();
                destinatarios = new ArrayList<>(subscriptores);
            }

            for (ISubscriptor subscriptor : destinatarios) {
                try {
                    subscriptor.onEvent(evento);
                } catch (RuntimeException ex) {
                    System.err.println("No se pudo atender el evento: " + ex.getMessage());
                }
            }
        }
    }

    @Override
    public synchronized void close() {
        cerrado = true;
        eventosPendientes.clear();
        subscriptores.clear();
        notifyAll();
    }
}
