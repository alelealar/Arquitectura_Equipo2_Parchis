package com.eq2.parchis.servidor;

import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.red.ConfiguracionRed;

import com.eq2.parchis.servidor.bus.BusEventosServidor;
import com.eq2.parchis.servidor.red.ProxyServidor;
import com.eq2.parchis.servidor.red.RegistroConexiones;

import com.eq2.parchis.servidor.dominio.Partida;

import com.eq2.parchis.servidor.gestores.IGestorTurno;
import com.eq2.parchis.servidor.gestores.GestorTurno;
import com.eq2.parchis.servidor.gestores.IGestorDado;
import com.eq2.parchis.servidor.gestores.GestorDado;
import com.eq2.parchis.servidor.gestores.GestorSala;
import com.eq2.parchis.servidor.gestores.IGestorFichas;
import com.eq2.parchis.servidor.gestores.GestorFichas;
import com.eq2.parchis.servidor.gestores.IGestorTablero;
import com.eq2.parchis.servidor.gestores.GestorTablero;

import com.eq2.parchis.servidor.mediador.IMediadorServidor;
import com.eq2.parchis.servidor.mediador.MediadorServidor;

import com.eq2.parchis.servidor.eventos.ManejadorEventosServidor;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Punto de entrada de ParchisServidor.jar.
 * Ensambla los componentes del servidor.
 */
public class ServidorMain {

    // Id de la partida que abre la sala.
    private static final Long ID_PARTIDA_SALA = 1L;

    public static void main(String[] args) {

        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : ConfiguracionRed.PUERTO_POR_DEFECTO;

        // 1. Crear el bus de eventos.
        IBusEventos bus = new BusEventosServidor();

        // 2. Crear el almacenamiento de partidas.
        Map<Long, Partida> partidas = new ConcurrentHashMap<>();

        // 3. Crear el registro de conexiones.
        RegistroConexiones registroConexiones = new RegistroConexiones();

        // 4. Instanciar los gestores.
        IGestorTurno gestorTurno = new GestorTurno();
        IGestorDado gestorDado = new GestorDado();
        IGestorFichas gestorFichas = new GestorFichas();
        IGestorTablero gestorTablero = new GestorTablero();

        // 5. Instanciar el mediador con la sala de la partida.
        IMediadorServidor mediador = new MediadorServidor(gestorTurno, gestorDado, gestorFichas, gestorTablero,
                crearSala(partidas), partidas);

        // 6. Instanciar el manejador de eventos; se suscribe al bus al crearse.
        new ManejadorEventosServidor(bus, mediador, registroConexiones);

        // 7. Instanciar el proxy del servidor.
        ProxyServidor proxy = new ProxyServidor(puerto, bus);

        // 8. Iniciar el servidor.
        try {
            proxy.iniciar();
            System.out.println(ConfiguracionRed.MENSAJE_SERVIDOR_LISTO + " " + proxy.getPuerto());
        } catch (IOException e) {
            System.err.println("No se pudo iniciar el servidor en el puerto " + puerto + ": " + e.getMessage());
            System.exit(1);
        }
    }

    // Partida única del servidor, en espera de jugadores.
    private static GestorSala crearSala(Map<Long, Partida> partidas) {
        Partida partida = new Partida(ID_PARTIDA_SALA);
        partidas.put(ID_PARTIDA_SALA, partida);
        return new GestorSala(partida);
    }
}
