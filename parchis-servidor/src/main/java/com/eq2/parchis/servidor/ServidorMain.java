/*package com.eq2.parchis.servidor;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.red.ConfiguracionRed;
import com.eq2.parchis.servidor.bus.BusEventosServidor;
import com.eq2.parchis.servidor.red.ProxyServidor;

import java.io.IOException;

*//**
 * Punto de entrada de ParchisServidor.jar.
 *
 * <p>Uso: {@code java -jar ParchisServidor.jar [puerto]}</p>
 *
 * <p>Ensambla los componentes del servidor. Pendiente: ManejadorEventosServidor,
 * FachadaServidor y gestores.</p>
 *//*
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
}*/
package com.eq2.parchis.servidor;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.red.ConfiguracionRed;
import com.eq2.parchis.comunes.enums.ColorJugador;

import com.eq2.parchis.servidor.bus.BusEventosServidor;
import com.eq2.parchis.servidor.red.ProxyServidor;
import com.eq2.parchis.servidor.red.RegistroConexiones;

import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.ConfiguracionPartida;

import com.eq2.parchis.servidor.gestores.IGestorTurno;
import com.eq2.parchis.servidor.gestores.GestorTurno;
import com.eq2.parchis.servidor.gestores.IGestorDado;
import com.eq2.parchis.servidor.gestores.GestorDado;
import com.eq2.parchis.servidor.gestores.GestorSala;

import com.eq2.parchis.servidor.mediador.IMediadorServidor;
import com.eq2.parchis.servidor.mediador.MediadorServidor;

import com.eq2.parchis.servidor.eventos.ManejadorEventosServidor;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Punto de entrada de ParchisServidor.jar.
 * Ensambla los componentes del servidor.
 */
public class ServidorMain {

    // H3: id de la partida que abre la sala.
    private static final Long ID_PARTIDA_SALA = 1L;

    public static void main(String[] args) {

        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : ConfiguracionRed.PUERTO_POR_DEFECTO;
        boolean modoPrueba = Arrays.asList(args).contains("--prueba-h5");

        // 1. Crear el bus de eventos.
        IBusEventos bus = new BusEventosServidor();

        // 2. Crear el almacenamiento de partidas.
        Map<Long, Partida> partidas = new ConcurrentHashMap<>();

        // 3. Crear el registro de conexiones.
        RegistroConexiones registroConexiones = new RegistroConexiones();

        // 4. Instanciar los gestores.
        IGestorTurno gestorTurno = new GestorTurno();
        IGestorDado gestorDado = new GestorDado();

        // 5. Instanciar la fachada.
        // H3: sin --prueba-h5 el servidor abre una sala con una partida en espera.
        IMediadorServidor fachada = modoPrueba
                ? new MediadorServidor(gestorTurno, gestorDado, partidas)
                : new MediadorServidor(gestorTurno, gestorDado, crearSala(partidas), partidas);

        // 6. Instanciar el manejador de eventos.
        ManejadorEventosServidor manejador = new ManejadorEventosServidor(bus, fachada, registroConexiones);

        // 7. Preparar partida provisional para H5.
        if (modoPrueba) {
            prepararPartidaPrueba(partidas, registroConexiones);
        }

        // 8. Instanciar el proxy del servidor.
        ProxyServidor proxy = new ProxyServidor(puerto, bus);

        // 9. Iniciar el servidor.
        try {
            proxy.iniciar();
            System.out.println(ConfiguracionRed.MENSAJE_SERVIDOR_LISTO + " " + proxy.getPuerto());
        } catch (IOException e) {
            System.err.println("No se pudo iniciar el servidor en el puerto " + puerto + ": " + e.getMessage());
            System.exit(1);
        }
    }

    // H3: partida única del servidor, en espera de jugadores.
    private static GestorSala crearSala(Map<Long, Partida> partidas) {
        Partida partida = new Partida(ID_PARTIDA_SALA);
        partidas.put(ID_PARTIDA_SALA, partida);
        return new GestorSala(partida);
    }

    /**
     * Prepara una partida provisional para realizar
     * las pruebas de integración correspondientes a H5.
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

        System.out.println("Partida de prueba H5 preparada.");

        System.out.println("Jugador inicial: " + partida.getTurnoActual().getJugadorActual().getNombre());
    }
}
