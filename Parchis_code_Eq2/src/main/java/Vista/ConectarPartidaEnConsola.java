package Vista;

import Controlador.ControlConexion;
import Dominio.Jugador;
import Dominio.ModeloCliente;
import ENUM.EstadoConexion;
import Simulacion.ClienteSimulado;
import Simulacion.ServidorSimulado;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Arranca el caso de uso "Conectarse a partida" en consola.
 *
 * Todo lo que todavía no existe (servidor, sockets, anfitrión y demás jugadores)
 * está simulado: se levanta un {@link ServidorSimulado} que "escucha" en
 * {@value ServidorSimulado#HOST}:{@value ServidorSimulado#PUERTO} y el nombre de usuario del
 * jugador está definido de antemano (precondición 2).
 *
 * Hay dos simulaciones:
 * 1. Ya existe una partida con tres jugadores y el usuario entra como el último (el cuarto).
 *    El anfitrión simulado acepta la solicitud después de unos segundos y la partida inicia.
 * 2. El usuario crea la partida: se inicia el servidor, entra automáticamente como anfitrión
 *    y le van llegando solicitudes de otros jugadores que acepta o rechaza. Al final puede
 *    empezar la partida con los jugadores que lograron entrar.
 *
 * En ambos casos la partida se juega con el flujo de prueba en consola de {@link JuegoEnConsola}.
 *
 * @author Equipo 2
 */
public class ConectarPartidaEnConsola {

    /** Nombre de usuario ya definido del jugador (precondición del caso de uso). */
    private static final String NOMBRE_USUARIO = "Oliver";

    /** Nombres de los jugadores simulados. */
    private static final String[] JUGADORES_SIMULADOS = {"Alejandra", "Valeria", "Julian"};

    /** Tiempo que tarda el anfitrión simulado en aceptar la solicitud del usuario (simulación 1). */
    private static final long ESPERA_ACEPTACION_MS = 3000;

    /** Mínimo de jugadores para poder empezar la partida. */
    private static final int MIN_JUGADORES = 2;

    private final Scanner entrada;

    /** Clientes simulados conectados a la sala (se conservan para que sigan recibiendo avisos). */
    private final List<ClienteSimulado> clientesSimulados = new ArrayList<>();

    public ConectarPartidaEnConsola() {
        this(new Scanner(System.in));
    }

    /**
     * @param entrada Entrada de consola que se usará durante todo el caso de uso.
     */
    public ConectarPartidaEnConsola(Scanner entrada) {
        this.entrada = entrada;
    }

    public void iniciar() {
        System.out.println("=======================================");
        System.out.println("   CU: CONECTARSE A PARTIDA (consola)  ");
        System.out.println("=======================================");
        System.out.println("Tu nombre de usuario: " + NOMBRE_USUARIO);
        System.out.println();
        System.out.println("Elige la simulación:");
        System.out.println("1. Ya hay una partida y entras como el último jugador");
        System.out.println("2. Creas la partida como anfitrión y aceptas a los jugadores que se van uniendo");
        System.out.print("Simulación: ");
        String simulacion = entrada.hasNextLine() ? entrada.nextLine().trim() : "";

        if (simulacion.equals("1")) {
            simularEntradaComoUltimoJugador();
        } else if (simulacion.equals("2")) {
            simularCreacionDePartida();
        } else {
            System.out.println("Opción no válida.");
        }
    }

    // ------------------------------------------------------------------
    // Simulación 1: entrar a una partida existente como el último jugador
    // ------------------------------------------------------------------

    private void simularEntradaComoUltimoJugador() {
        ServidorSimulado servidor = new ServidorSimulado();

        // Sala previa: tres jugadores simulados. Quedan en modo silencioso (no se ve su perspectiva)
        // y el anfitrión tarda unos segundos en aceptar la solicitud del usuario.
        for (String nombre : JUGADORES_SIMULADOS) {
            ClienteSimulado cliente = new ClienteSimulado(nombre, servidor, entrada);
            cliente.setModoSilencioso(true);
            cliente.conectar();
            clientesSimulados.add(cliente);
        }
        clientesSimulados.get(0).setRetardoAceptacion(ESPERA_ACEPTACION_MS);

        System.out.println();
        System.out.println("[SIMULACIÓN] Ya hay una partida en espera con "
                + JUGADORES_SIMULADOS[0] + " (anfitrión), " + JUGADORES_SIMULADOS[1]
                + " y " + JUGADORES_SIMULADOS[2] + ". Entrarás como el último jugador.");

        ModeloCliente modelo = new ModeloCliente(NOMBRE_USUARIO);
        VistaConexionConsola vista = nuevaVista(modelo, servidor);

        vista.iniciar();

        if (modelo.getEstadoConexion() == EstadoConexion.EN_SALA) {
            System.out.println();
            System.out.println("[SIMULACIÓN] La sala está completa. El anfitrión inicia la partida...");
            empezarPartida(modelo.getJugadores());
        }
    }

    // ------------------------------------------------------------------
    // Simulación 2: crear la partida como anfitrión
    // ------------------------------------------------------------------

    private void simularCreacionDePartida() {
        ServidorSimulado servidor = new ServidorSimulado();
        ModeloCliente modelo = new ModeloCliente(NOMBRE_USUARIO);
        VistaConexionConsola vista = nuevaVista(modelo, servidor);

        System.out.println();
        System.out.println("--- CREAR PARTIDA ---");
        System.out.println("Dirección del servidor: " + ServidorSimulado.HOST);
        System.out.println("Puerto: " + ServidorSimulado.PUERTO);
        System.out.println("Iniciando servidor...");
        System.out.println("Servidor en ejecución. Conectándote como anfitrión...");

        // El cliente ya conoce los datos de su propio servidor: no se piden al jugador
        vista.conectarAutomaticamente(ServidorSimulado.HOST, ServidorSimulado.PUERTO);

        if (modelo.getEstadoConexion() != EstadoConexion.EN_SALA) {
            return;
        }

        // Postcondición 2: los demás jugadores solicitan unirse y el anfitrión decide
        System.out.println();
        System.out.println("[SIMULACIÓN] Otros jugadores van a solicitar unirse a tu partida.");
        for (String nombre : JUGADORES_SIMULADOS) {
            ClienteSimulado nuevo = new ClienteSimulado(nombre, servidor, entrada);
            nuevo.setModoSilencioso(true); // solo se ve la perspectiva del anfitrión
            clientesSimulados.add(nuevo);
            System.out.println();
            System.out.println("[SIMULACIÓN] " + nombre + " solicita unirse...");
            nuevo.conectar();
        }

        menuEmpezarPartida(modelo);
    }

    /**
     * Al final de la simulación 2 el anfitrión puede empezar la partida con los
     * jugadores que lograron entrar (los rechazados no participan).
     */
    private void menuEmpezarPartida(ModeloCliente modelo) {
        while (true) {
            System.out.println();
            System.out.println("[SIMULACIÓN] Jugadores en la sala: " + modelo.getJugadores().size());
            if (modelo.getJugadores().size() >= MIN_JUGADORES) {
                System.out.println("1. Empezar partida");
            } else {
                System.out.println("(Se necesitan al menos " + MIN_JUGADORES + " jugadores para empezar)");
            }
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            String opcion = entrada.hasNextLine() ? entrada.nextLine().trim() : "0";

            if (opcion.equals("1") && modelo.getJugadores().size() >= MIN_JUGADORES) {
                empezarPartida(modelo.getJugadores());
                return;
            }
            if (opcion.equals("0")) {
                System.out.println("Saliendo...");
                return;
            }
            System.out.println("Opción no válida.");
        }
    }

    // ------------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------------

    private VistaConexionConsola nuevaVista(ModeloCliente modelo, ServidorSimulado servidor) {
        ControlConexion controlador = new ControlConexion(modelo, servidor);
        VistaConexionConsola vista = new VistaConexionConsola(modelo, controlador, entrada, "");
        modelo.agregarObserver(vista);
        return vista;
    }

    /**
     * Conecta con el flujo de prueba del juego en consola, usando como jugadores
     * a los que quedaron registrados en la sala (en orden de llegada).
     */
    private void empezarPartida(List<Jugador> jugadoresSala) {
        List<Jugador> jugadores = new ArrayList<>();
        for (Jugador j : jugadoresSala) {
            jugadores.add(new Jugador(j.getIdJugador(), j.getNombre(), j.getColor(), j.getAvatar()));
        }
        new JuegoEnConsola().iniciar(jugadores, entrada);
    }
}
