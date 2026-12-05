package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.servidor.dominio.Ficha;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;

import java.util.List;
import java.util.Objects;

/**
 * Valida y ejecuta el movimiento de las fichas que ya están en el tablero o en el pasillo.
 * Las reglas del recorrido (barreras, rebote, captura, meta) las aplica el dominio.
 */
public class GestorFichas implements IGestorFichas {

    @Override
    public void validarMovimiento(Partida partida, Long idJugador, Long idFicha) {
        Ficha ficha = buscarFicha(partida, idFicha);
        if (ficha == null) {
            throw new IllegalStateException("La ficha no existe.");
        }
        if (!Objects.equals(ficha.getJugador().getIdJugador(), idJugador)) {
            throw new IllegalStateException("La ficha no es tuya.");
        }
        if (ficha.getEstado() == EstadoFicha.EN_META) {
            throw new IllegalStateException("La ficha ya está en la meta.");
        }
        if (ficha.getEstado() == EstadoFicha.EN_BASE) {
            // TODO: permitir sacar la ficha de la base con el número de salida.
            throw new IllegalStateException("La ficha sigue en la base.");
        }
        if (!partida.getTablero().verificarTrayectoriaLibre(ficha, valorPendiente(partida))) {
            throw new IllegalStateException("Hay una barrera en el camino.");
        }
    }

    @Override
    public int moverFicha(Partida partida, Long idFicha) {
        int valor = valorPendiente(partida);
        partida.solicitarMovimiento(Math.toIntExact(idFicha));
        return valor;
    }

    // El dominio usa siempre el primer movimiento pendiente del turno.
    private int valorPendiente(Partida partida) {
        List<Integer> pendientes = partida.getTurnoActual().getMovimientosPendientes();
        if (pendientes.isEmpty()) {
            throw new IllegalStateException("No tienes movimientos pendientes.");
        }
        return pendientes.get(0);
    }

    private Ficha buscarFicha(Partida partida, Long idFicha) {
        for (Jugador jugador : partida.getOrdenJugadores()) {
            if (jugador.getFichas() == null) {
                continue;
            }
            for (Ficha ficha : jugador.getFichas()) {
                if (Objects.equals(ficha.getIdFicha(), idFicha)) {
                    return ficha;
                }
            }
        }
        return null;
    }
}
