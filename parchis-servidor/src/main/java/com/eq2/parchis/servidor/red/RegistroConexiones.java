package com.eq2.parchis.servidor.red;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mantiene la asociación entre las conexiones
 * de los clientes y los jugadores registrados.
 */
public class RegistroConexiones {

    private final Map<Long, Long> jugadoresPorConexion = new ConcurrentHashMap<>();

    public void registrarJugador(Long idConexion, Long idJugador) {
        jugadoresPorConexion.put(idConexion, idJugador);
    }

    public Long obtenerIdJugador(Long idConexion) {
        if (idConexion == null) {
            return null;
        }
        return jugadoresPorConexion.get(idConexion);
    }

    public void eliminarConexion(Long idConexion) {
        if (idConexion != null) {
            jugadoresPorConexion.remove(idConexion);
        }
    }

    public boolean existeConexion(Long idConexion) {
        return idConexion != null && jugadoresPorConexion.containsKey(idConexion);
    }
}