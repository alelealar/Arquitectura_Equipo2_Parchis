package com.eq2.parchis.comunes.enums;

public enum EstadoPartida {
    /**
     * La partida está creada y esperando a que se unan los jugadores o se confirme el inicio.
     */
    EN_ESPERA,

    /**
     * La partida se encuentra activa y los jugadores están realizando sus turnos.
     */
    EN_CURSO,

    /**
     * La partida ha concluido al determinarse un ganador o por cancelación.
     */
    FINALIZADA
}
