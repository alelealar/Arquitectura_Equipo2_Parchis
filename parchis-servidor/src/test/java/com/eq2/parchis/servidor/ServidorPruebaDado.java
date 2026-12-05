package com.eq2.parchis.servidor;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.red.ConfiguracionRed;

import com.eq2.parchis.servidor.bus.BusEventosServidor;
import com.eq2.parchis.servidor.dominio.ConfiguracionPartida;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.eventos.ManejadorEventosServidor;
import com.eq2.parchis.servidor.gestores.GestorDado;
import com.eq2.parchis.servidor.gestores.GestorTurno;
import com.eq2.parchis.servidor.mediador.MediadorServidor;
import com.eq2.parchis.servidor.red.ProxyServidor;
import com.eq2.parchis.servidor.red.RegistroConexiones;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Arranque de prueba del lanzamiento de dado, sin sala: la partida 1 ya está iniciada
 * con Oliver (101) y Vale (102), y las conexiones 1 y 2 quedan asociadas a ellos.
 * Se usa con ClientePruebaDado y se ejecuta desde IntelliJ; no forma parte del jar.
 *
 * <p>Argumentos: [puerto]</p>
 */
public class ServidorPruebaDado {

    public static void main(String[] args) {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : ConfiguracionRed.PUERTO_POR_DEFECTO;

        IBusEventos bus = new BusEventosServidor();
        Map<Long, Partida> partidas = new ConcurrentHashMap<>();
        RegistroConexiones registroConexiones = new RegistroConexiones();
        MediadorServidor mediador = new MediadorServidor(new GestorTurno(), new GestorDado(), partidas);
        new ManejadorEventosServidor(bus, mediador, registroConexiones);
        prepararPartidaPrueba(partidas, registroConexiones);

        ProxyServidor proxy = new ProxyServidor(puerto, bus);
        try {
            proxy.iniciar();
            System.out.println(ConfiguracionRed.MENSAJE_SERVIDOR_LISTO + " " + proxy.getPuerto());
        } catch (IOException e) {
            System.err.println("No se pudo iniciar el servidor en el puerto " + puerto + ": " + e.getMessage());
            System.exit(1);
        }
    }

    /**
     * Prepara una partida provisional para realizar
     * las pruebas de integración del lanzamiento de dado.
     */
    private static void prepararPartidaPrueba(Map<Long, Partida> partidas, RegistroConexiones registroConexiones) {
        Jugador jugador1 = new Jugador(
                101L,
                "Oliver",
                ColorJugador.ROJO,
                null
        );

        Jugador jugador2 = new Jugador(
                102L,
                "Vale",
                ColorJugador.AZUL,
                null
        );

        ConfiguracionPartida configuracion = new ConfiguracionPartida(4, 4, 5, 5);

        Partida partida = new Partida(
                1L,
                List.of(jugador1, jugador2),
                configuracion
        );

        partida.iniciarPartida();
        partidas.put(1L, partida);

        // Asociaciones provisionales para pruebas.
        registroConexiones.registrarJugador(1L, 101L);
        registroConexiones.registrarJugador(2L, 102L);

        System.out.println("Partida de prueba preparada.");

        System.out.println("Jugador inicial: " + partida.getTurnoActual().getJugadorActual().getNombre());
    }
}
