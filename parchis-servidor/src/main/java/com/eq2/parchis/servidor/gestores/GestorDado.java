package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.dominio.Ficha;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona los lanzamientos del dado y transforma
 * los resultados del dominio en DTOs.
 */
public class GestorDado implements IGestorDado {

    @Override
    public DadoLanzadoDTO lanzarDado(Partida partida) {
        // Guardamos el jugador antes del lanzamiento porque el turno podría cambiar.
        Long idJugador = partida.getTurnoActual().getJugadorActual().getIdJugador();

        // Ejecutamos las reglas del dominio.
        partida.lanzarDado();
        int resultado = partida.getResultadoDado();
        List<FichaDTO> fichasMovibles = obtenerFichasMovibles(partida);

        return new DadoLanzadoDTO(
                partida.getIdPartida(),
                idJugador,
                resultado,
                fichasMovibles
        );
    }

    @Override
    public List<FichaDTO> obtenerFichasMovibles(Partida partida) {
        List<FichaDTO> fichasDTO = new ArrayList<>();
        for (Ficha ficha : partida.getFichasDisponibles()) {
            fichasDTO.add(convertirFichaDTO(ficha));
        }
        return fichasDTO;
    }

    /**
     * Convierte una ficha del dominio en un DTO
     * para enviarla mediante la comunicación.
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