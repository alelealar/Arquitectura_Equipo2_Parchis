package com.parchis.comunes.red;

/** Permite que el socket avise al proxy cuando recibe un mensaje. */
public interface IReceptorMensajes {
    void recibirTramaTCP(String trama);
    void conexionCerrada(String mensaje);
}
