package com.parchis.servidor.dominio;

import java.util.HashMap;
import java.util.Map;

/** Guarda las salas disponibles mientras el servidor está abierto. */
public class ServidorJuego {
    private Map<String, Partida> partidasDisponibles;
    private String infoConexion;

    public ServidorJuego(String infoConexion) {
        this.infoConexion = infoConexion;
        this.partidasDisponibles = new HashMap<>();
    }

    // synchronized evita que dos conexiones modifiquen el registro al mismo tiempo.
    public synchronized String registrarPartidaDisponible(String idPartida, Partida partida) {
        if (partida.getEstadoPartida() != EstadoPartida.EN_ESPERA) {
            throw new IllegalArgumentException("La partida no está en espera.");
        }
        if (!idPartida.equals(partida.getIdPartida()) || partidasDisponibles.containsKey(idPartida)) {
            throw new IllegalArgumentException("El identificador de la partida no es válido.");
        }
        partidasDisponibles.put(idPartida, partida);
        return infoConexion;
    }

    public synchronized void darDeBajaPartida(String idPartida) {
        partidasDisponibles.remove(idPartida);
    }

    public synchronized Partida getPartidaDisponible(String idPartida) {
        return partidasDisponibles.get(idPartida);
    }

    public synchronized int getCantidadPartidas() {
        return partidasDisponibles.size();
    }
}
