package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.dtos.FichaIncorporadaDTO;
import com.eq2.parchis.servidor.dominio.Partida;

/**
 * Contrato para validar y ejecutar el movimiento de una ficha.
 */
public interface IGestorFichas {

    // Revisa que la ficha pueda usar el movimiento pendiente; si no, lanza el motivo.
    void validarMovimiento(Partida partida, Long idJugador, Long idFicha);

    // Mueve la ficha con el movimiento pendiente y devuelve el valor usado.
    int moverFicha(Partida partida, Long idFicha);

    FichaIncorporadaDTO incorporarFicha(Partida partida, Long idJugador, Long idFicha);

}
