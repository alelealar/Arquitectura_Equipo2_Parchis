package com.eq2.parchis.servidor.red;

import com.eq2.parchis.comunes.eventos.Evento;

/**
 * Evento interno del servidor, la conexión indicada en idConexionOrigen se cerro.
 * No viaja por la red, permite retirar al jugador de la sala.
 */
public class ConexionCerradaEvento extends Evento {
    private static final long serialVersionUID = 1L;
}
