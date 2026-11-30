package Vista;

import Controlador.IControladorCliente;
import Dominio.Jugador;
import Dominio.SolicitudEntrante;
import ENUM.MotivoRechazo;
import Modelo.IModeloCliente;
import Modelo.IObserver;

import java.util.List;
import java.util.Scanner;

/**
 * Vista en consola del caso de uso "Conectarse a partida".
 * Muestra las pantallas del caso de uso (Menú principal, Conectarse a partida,
 * Esperar confirmación, Error al unirse, Solicitud rechazada y Sala de espera),
 * atiende las solicitudes de los jugadores cuando el cliente es el anfitrión y
 * se actualiza cuando el modelo le avisa de un cambio (Patrón Observer).
 *
 * @author Equipo 2
 */
public class VistaConexionConsola implements IObserver {

    /** Máximo de jugadores por partida (mockeado: más adelante saldrá de la configuración). */
    private static final int MAX_JUGADORES = 4;

    private final IModeloCliente modelo;

    private final IControladorCliente controlador;

    private final Scanner entrada;

    /** Texto que se antepone a cada línea para distinguir a los clientes simulados ("" en el cliente principal). */
    private final String prefijo;

    /** Si es true no imprime nada y el anfitrión acepta solicitudes automáticamente. */
    private boolean silenciosa;

    /** Tiempo (ms) que tarda el anfitrión simulado en aceptar una solicitud (solo en modo silencioso). */
    private long retardoRespuestaMs;

    /**
     * @param modelo      Modelo del cliente que observa esta vista.
     * @param controlador Controlador al que la vista le delega las acciones del usuario.
     * @param entrada     Entrada de consola (se comparte entre todas las vistas).
     * @param prefijo     Etiqueta para identificar al cliente en la consola ("" para el cliente principal).
     */
    public VistaConexionConsola(IModeloCliente modelo, IControladorCliente controlador, Scanner entrada, String prefijo) {
        this.modelo = modelo;
        this.controlador = controlador;
        this.entrada = entrada;
        this.prefijo = prefijo;
    }

    public void setSilenciosa(boolean silenciosa) {
        this.silenciosa = silenciosa;
    }

    public void setRetardoRespuestaMs(long retardoRespuestaMs) {
        this.retardoRespuestaMs = retardoRespuestaMs;
    }

    /**
     * Conecta al servidor sin pedir la dirección ni el puerto (cuando el jugador
     * crea la partida, el cliente ya conoce los datos de su propio servidor).
     */
    public void conectarAutomaticamente(String host, int puerto) {
        controlador.solicitarConexion(host, puerto);
    }

    // ------------------------------------------------------------------
    // Flujo del usuario (cliente principal)
    // ------------------------------------------------------------------

    /**
     * Muestra el menú principal y atiende el caso de uso hasta que el jugador
     * llegue a la sala de espera o decida salir.
     */
    public void iniciar() {
        while (true) {
            imprimir("");
            imprimir("=======================================");
            imprimir("         PARCHÍS - MENÚ PRINCIPAL      ");
            imprimir("=======================================");
            imprimir("Jugador: " + modelo.getNombreJugador());
            imprimir("1. Conectarse");
            imprimir("0. Salir");
            imprimirSinSalto("Opción: ");

            String opcion = leer();
            if (opcion == null) {
                return;
            }
            switch (opcion.trim()) {
                case "1":
                    if (conectarAPartida()) {
                        return; // Fin del caso de uso: el jugador ve la sala de espera
                    }
                    break;
                case "0":
                    imprimir("Saliendo...");
                    return;
                default:
                    imprimir("Opción no válida.");
            }
        }
    }

    /**
     * Pantalla "Conectarse a partida" (pasos 2 al 6 y flujos alternativos).
     *
     * @return true si el jugador llegó a la sala de espera, false si regresó al menú principal.
     */
    private boolean conectarAPartida() {
        while (true) {
            imprimir("");
            imprimir("--- CONECTARSE A PARTIDA ---");
            imprimirSinSalto("Dirección del servidor: ");
            String host = leer();
            if (host == null) {
                return false;
            }
            Integer puerto = leerEntero("Puerto: ");
            if (puerto == null) {
                continue;
            }
            imprimir("1. Conectar");
            imprimir("2. Volver al menú principal");
            imprimirSinSalto("Opción: ");
            String opcion = leer();
            if (opcion == null || opcion.trim().equals("2")) {
                return false;
            }
            if (!opcion.trim().equals("1")) {
                imprimir("Opción no válida.");
                continue;
            }

            controlador.solicitarConexion(host.trim(), puerto);

            switch (modelo.getEstadoConexion()) {
                case EN_SALA:
                    return true;
                case ERROR_CONEXION:
                    // El jugador presiona "Volver" y regresa a la pantalla de conectarse (paso 2)
                    esperarBoton("1. Volver");
                    break;
                case SOLICITUD_RECHAZADA:
                    esperarBoton("1. Aceptar");
                    // Nombre repetido: regresa al menú principal para cambiar de nombre
                    if (modelo.getMotivoRechazo() == MotivoRechazo.NOMBRE_DUPLICADO) {
                        return false;
                    }
                    break;
                default:
                    return false;
            }
        }
    }

    /**
     * Espera a que el jugador presione el único botón de una pantalla.
     */
    private void esperarBoton(String boton) {
        imprimir(boton);
        imprimirSinSalto("Opción: ");
        leer();
    }

    // ------------------------------------------------------------------
    // Observer: reacción a los cambios del modelo
    // ------------------------------------------------------------------

    @Override
    public void actualizar(String evento) {
        if (silenciosa && !evento.equals("SOLICITUD_RECIBIDA")) {
            return;
        }
        switch (evento) {
            case "ESPERANDO_CONFIRMACION":
                imprimir("");
                imprimir("--- ESPERAR CONFIRMACIÓN ---");
                imprimir("Solicitud enviada. Esperando respuesta del anfitrión...");
                break;
            case "ERROR_CONEXION":
                imprimir("");
                imprimir("--- ERROR AL UNIRSE A LA PARTIDA ---");
                imprimir(modelo.getMensajeError());
                break;
            case "SOLICITUD_RECHAZADA":
                imprimir("");
                imprimir("--- SOLICITUD RECHAZADA ---");
                imprimir(modelo.getMotivoRechazo().getMensaje());
                break;
            case "EN_SALA":
                mostrarSalaEspera();
                break;
            case "JUGADOR_UNIDO":
                Jugador nuevo = modelo.getJugadores().get(modelo.getJugadores().size() - 1);
                imprimir("» " + nuevo.getNombre() + " se unió a la partida ("
                        + modelo.getJugadores().size() + "/" + MAX_JUGADORES + ")");
                if (prefijo.isEmpty()) {
                    mostrarSalaEspera();
                }
                break;
            case "SOLICITUD_RECIBIDA":
                atenderSolicitudEntrante();
                break;
            default:
                break;
        }
    }

    /**
     * Pantalla "Sala de espera" con la lista de jugadores conectados.
     */
    private void mostrarSalaEspera() {
        List<Jugador> jugadores = modelo.getJugadores();
        imprimir("");
        imprimir("--- SALA DE ESPERA ---");
        imprimir("Jugadores conectados (" + jugadores.size() + "/" + MAX_JUGADORES + "):");
        int numero = 1;
        for (Jugador j : jugadores) {
            String etiquetas = "";
            if (modelo.getAnfitrion() != null && j.getIdJugador().equals(modelo.getAnfitrion().getIdJugador())) {
                etiquetas += " [Anfitrión]";
            }
            if (j.getNombre().equalsIgnoreCase(modelo.getNombreJugador())) {
                etiquetas += " (tú)";
            }
            imprimir("   " + numero++ + ". " + j.getNombre() + " - " + j.getColor() + etiquetas);
        }
    }

    /**
     * Pantalla del anfitrión: muestra la solicitud de un jugador y pide
     * "Aceptar" o "Rechazar".
     */
    private void atenderSolicitudEntrante() {
        List<SolicitudEntrante> solicitudes = modelo.getSolicitudesEntrantes();
        if (solicitudes.isEmpty()) {
            return;
        }
        SolicitudEntrante solicitud = solicitudes.get(solicitudes.size() - 1);

        if (silenciosa) {
            esperar(retardoRespuestaMs);
            controlador.responderSolicitud(solicitud.getIdSolicitud(), true);
            return;
        }

        imprimir("");
        imprimir("--- SOLICITUD DE CONEXIÓN (eres el anfitrión) ---");
        imprimir("El jugador \"" + solicitud.getNombreJugador() + "\" desea unirse a la partida.");
        while (true) {
            imprimir("1. Aceptar");
            imprimir("2. Rechazar");
            imprimirSinSalto("Opción: ");
            String opcion = leer();
            if (opcion == null) {
                return;
            }
            if (opcion.trim().equals("1")) {
                controlador.responderSolicitud(solicitud.getIdSolicitud(), true);
                return;
            }
            if (opcion.trim().equals("2")) {
                controlador.responderSolicitud(solicitud.getIdSolicitud(), false);
                return;
            }
            imprimir("Opción no válida.");
        }
    }

    // ------------------------------------------------------------------
    // Utilidades de consola
    // ------------------------------------------------------------------

    private void imprimir(String texto) {
        if (silenciosa) {
            return;
        }
        System.out.println(prefijo.isEmpty() || texto.isEmpty() ? texto : prefijo + " " + texto);
    }

    private void imprimirSinSalto(String texto) {
        if (silenciosa) {
            return;
        }
        System.out.print(prefijo.isEmpty() ? texto : prefijo + " " + texto);
    }

    private void esperar(long milisegundos) {
        if (milisegundos <= 0) {
            return;
        }
        try {
            Thread.sleep(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String leer() {
        return entrada.hasNextLine() ? entrada.nextLine() : null;
    }

    private Integer leerEntero(String pregunta) {
        imprimirSinSalto(pregunta);
        String texto = leer();
        if (texto == null) {
            return null;
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            imprimir("Escribe un número válido.");
            return null;
        }
    }
}
