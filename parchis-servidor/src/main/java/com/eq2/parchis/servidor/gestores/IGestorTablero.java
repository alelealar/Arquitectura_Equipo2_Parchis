package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.servidor.dominio.Partida;

import java.util.List;
import java.util.Map;

/**
 * Contrato para describir el estado del tablero con DTOs.
 */
public interface IGestorTablero {

    // Estado de todas las fichas de la partida, por id.
    Map<Long, FichaDTO> obtenerFichas(Partida partida);

    // Fichas cuyo lugar o estado cambió respecto a un estado anterior, más la ficha movida
    // aunque termine donde estaba (por ejemplo, al rebotar en la meta).
    List<FichaDTO> compararCambios(Map<Long, FichaDTO> antes, Partida partida, Long idFichaMovida);

    // Fichas que pueden usar el movimiento pendiente; vacía si no queda ninguno.
    List<FichaDTO> obtenerFichasMovibles(Partida partida);
}
