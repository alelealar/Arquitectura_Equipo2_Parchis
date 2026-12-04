package com.eq2.parchis.servidor.mediador;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.dtos.PenalizacionDTO;
import com.eq2.parchis.comunes.dtos.SolicitudLanzarDadoDTO;
import com.eq2.parchis.comunes.dtos.TurnoCambiadoDTO;

import com.eq2.parchis.servidor.dominio.Ficha;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.dominio.Turno;

import com.eq2.parchis.servidor.gestores.IGestorDado;
import com.eq2.parchis.servidor.gestores.IGestorTurno;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoLanzamiento;

import java.util.Map;
import java.util.Objects;

/**
 * Fachada que coordina las operaciones
 * de los gestores del servidor.
 */
public class MediadorServidor implements IMediadorServidor {

    private final IGestorTurno gestorTurno;
    private final IGestorDado gestorDado;

    private final Map<Long, Partida> partidas;

    public MediadorServidor(IGestorTurno gestorTurno, IGestorDado gestorDado, Map<Long, Partida> partidas) {
        this.gestorTurno = Objects.requireNonNull(gestorTurno);
        this.gestorDado = Objects.requireNonNull(gestorDado);
        this.partidas = Objects.requireNonNull(partidas);
    }

    @Override
    public ResultadoLanzamiento lanzarDado(SolicitudLanzarDadoDTO solicitud, Long idJugador) {
        if (solicitud == null || solicitud.getIdPartida() == null) {
            throw new IllegalArgumentException("La solicitud de lanzamiento es inválida.");
        }
        Partida partida = partidas.get(solicitud.getIdPartida());
        if (partida == null) {
            throw new IllegalStateException("La partida no existe.");
        }
        synchronized (partida) {
            // 1. Validar que el jugador pueda lanzar.
            gestorTurno.validarLanzamiento(partida, idJugador);

            // 2. Guardar el estado anterior al lanzamiento.
            Long idJugadorAnterior = gestorTurno.obtenerIdJugadorActual(partida);
            Turno turnoAnterior = partida.getTurnoActual();
            int lanzamientosAnteriores = turnoAnterior.getLanzamientosRealizados();
            Ficha ultimaFichaMovida = turnoAnterior.getUltimaFichaMovida();

            // 3. Ejecutar el lanzamiento.
            DadoLanzadoDTO dadoLanzado = gestorDado.lanzarDado(partida);

            // 4. Detectar penalización.
            PenalizacionDTO penalizacion = null;
            if (dadoLanzado.getResultadoDado() == 6 && lanzamientosAnteriores + 1 >= Turno.MAX_LANZAMIENTOS) {
                FichaDTO fichaPenalizada = null;
                if (ultimaFichaMovida != null) {
                    fichaPenalizada = convertirFichaDTO(ultimaFichaMovida);
                }
                penalizacion = new PenalizacionDTO(
                        partida.getIdPartida(),
                        idJugadorAnterior,
                        fichaPenalizada,
                        "Penalización por tres seises consecutivos."
                );
            }

            // 5. Detectar cambio de turno.
            Long idJugadorActual = gestorTurno.obtenerIdJugadorActual(partida);
            TurnoCambiadoDTO turnoCambiado = null;
            if (!Objects.equals(idJugadorAnterior, idJugadorActual)) {
                turnoCambiado = new TurnoCambiadoDTO(
                        partida.getIdPartida(),
                        idJugadorAnterior,
                        idJugadorActual
                );
            }

            // 6. Devolver los resultados.
            return new ResultadoLanzamiento(
                    dadoLanzado,
                    penalizacion,
                    turnoCambiado
            );
        }
    }

    //METODOS PRIVADOS AUXILIARES

    /**
     * Convierte una ficha del dominio en un DTO.
     */
    private FichaDTO convertirFichaDTO(Ficha ficha) {
        Integer numeroCasilla = null;
        if (ficha.getCasillaActual() != null) {
            numeroCasilla = ficha.getCasillaActual().getNumeroCasilla();
        }
        return new FichaDTO(
                ficha.getIdFicha(),
                ficha.getJugador().getIdJugador(),
                ficha.getJugador().getColor(),
                ficha.getEstado(),
                ficha.getPasosDados(),
                numeroCasilla
        );
    }
}