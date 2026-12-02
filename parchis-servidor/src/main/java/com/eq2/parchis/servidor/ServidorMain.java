package com.eq2.parchis.servidor;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.red.ConfiguracionRed;
import com.eq2.parchis.servidor.bus.BusEventosServidor;
import com.eq2.parchis.servidor.red.ProxyServidor;

import java.io.IOException;

/**
 * Punto de entrada de ParchisServidor.jar.
 *
 * <p>Uso: {@code java -jar ParchisServidor.jar [puerto]}</p>
 *
 * <p>Ensambla los componentes del servidor. Pendiente: ManejadorEventosServidor,
 * FachadaServidor y gestores.</p>
 */
public class ServidorMain {

    public static void main(String[] args) {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : ConfiguracionRed.PUERTO_POR_DEFECTO;

        IBusEventos bus = new BusEventosServidor();
        ProxyServidor proxy = new ProxyServidor(puerto, bus);

        try {
            proxy.iniciar();
            // El LanzadorServidor del cliente espera esta línea exacta
            System.out.println(ConfiguracionRed.MENSAJE_SERVIDOR_LISTO + " " + proxy.getPuerto());
        } catch (IOException e) {
            System.err.println("No se pudo iniciar el servidor en el puerto " + puerto + ": " + e.getMessage());
            System.exit(1);
        }
    }
}
