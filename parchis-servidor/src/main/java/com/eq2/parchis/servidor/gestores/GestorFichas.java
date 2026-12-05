package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.dtos.FichaIncorporadaDTO;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.comunes.enums.EstadoPartida;
import com.eq2.parchis.servidor.dominio.Ficha;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;

import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.toList;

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
        if (!partida.getTablero().verificarTrayectoriaLibre(ficha, valorMovimientoEsperado(partida))) {
            throw new IllegalStateException("Hay una barrera en el camino.");
        }
    }

    @Override
    public int moverFicha(Partida partida, Long idFicha) {
        int valor = valorMovimientoEsperado(partida);
        partida.solicitarMovimiento(Math.toIntExact(idFicha));
        return valor;
    }

    @Override
    public FichaIncorporadaDTO incorporarFicha(Partida partida, Long idJugador, Long idFicha) {
        if (partida == null) {
            throw new IllegalStateException("La partida no existe.");
        }
        if (partida.getEstadoPartida() != EstadoPartida.EN_CURSO) {
            throw new IllegalStateException("La partida no se encuentra en curso.");
        }
        if (partida.getTurnoActual() == null || partida.getTurnoActual().getJugadorActual() == null) {
            throw new IllegalStateException("No existe un turno activo.");
        }
        Jugador jugadorActual = partida.getTurnoActual().getJugadorActual();
        if (idJugador == null || !Objects.equals(jugadorActual.getIdJugador(), idJugador)) {
            throw new IllegalStateException("No es el turno del jugador.");
        }
        if (idFicha == null) {
            throw new IllegalArgumentException("El identificador de la ficha es obligatorio.");
        }
        Ficha ficha = jugadorActual.getFichas()
                .stream()
                .filter(f -> Objects.equals(f.getIdFicha(), idFicha))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("La ficha no pertenece al jugador."));

        if (ficha.getEstado() != EstadoFicha.EN_BASE) {
            throw new IllegalStateException("La ficha no se encuentra en la base.");
        }

        Ficha fichaRival = partida.getTablero().obtenerFichaRivalEnSalida(jugadorActual);
        partida.incorporarFichaATablero(idFicha);

        List<FichaDTO> fichasMovibles =
                partida.getFichasDisponibles()
                        .stream()
                        .map(ConversorFichas::aDTO)
                        .toList();

        FichaDTO fichaCapturada = null;
        if (fichaRival != null && fichaRival.getEstado() == EstadoFicha.EN_BASE) {
            fichaCapturada = ConversorFichas.aDTO(fichaRival);
        }
        return new FichaIncorporadaDTO(
                partida.getIdPartida(),
                idJugador,
                ConversorFichas.aDTO(ficha),
                fichaCapturada,
                fichasMovibles
        );
    }

    private int valorMovimientoEsperado(Partida partida) {
        if (partida != null && partida.isBonoMetaPendiente()
                && partida.getTurnoActual() != null
                && partida.getTurnoActual().getMovimientosPendientes().contains(10)) {
            return 10;
        }
        if (partida != null && partida.isBonoCapturaPendiente()
                && partida.getTurnoActual() != null
                && partida.getTurnoActual().getMovimientosPendientes().contains(20)) {
            return 20;
        }
        return valorPendiente(partida);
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
