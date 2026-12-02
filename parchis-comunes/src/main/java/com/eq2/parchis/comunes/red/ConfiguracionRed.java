package com.eq2.parchis.comunes.red;

/**
 * Constantes de red que cliente y servidor deben compartir.
 */
public final class ConfiguracionRed {

    // Puerto que usa el servidor si no se le pasa otro como argumento.
    public static final int PUERTO_POR_DEFECTO = 5000;


    // El LanzadorServidor del cliente espera esta línea antes de conectarse.
    public static final String MENSAJE_SERVIDOR_LISTO = "SERVIDOR_LISTO";

    // Tiempo máximo para establecer la conexión TCP con el servidor.
    public static final int TIEMPO_CONEXION_MS = 5000;

    private ConfiguracionRed() {
    }
}
