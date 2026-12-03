package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.dtos.DadoLanzadoDTO;
import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.servidor.dominio.Partida;

import java.util.List;

/**
 * Contrato para gestionar los lanzamientos
 * de dado de una partida.
 */
public interface IGestorDado {

    DadoLanzadoDTO lanzarDado(Partida partida);

    List<FichaDTO> obtenerFichasMovibles(Partida partida);
}