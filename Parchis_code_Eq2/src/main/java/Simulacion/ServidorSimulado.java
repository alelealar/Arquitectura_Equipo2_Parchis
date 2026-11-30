package Simulacion;

import Controlador.IControladorCliente;
import Dominio.Jugador;
import Dominio.Partida;
import Servidor.GestorSala;
import Servidor.ResultadoConexion;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servidor simulado (mock) que vive en el mismo proceso que los clientes.
 * Sustituye a los sockets mientras no exista el manejo de red: "escucha" en una
 * dirección y puerto fijos, lleva el registro de las conexiones abiertas y se
 * comunica con los clientes llamando directamente a su {@link IControladorCliente}.
 *
 * Toda la lógica de la sala (validaciones, solicitudes pendientes y registro de
 * jugadores) se delega en el {@link GestorSala}.
 *
 * @author Equipo 2
 */
public class ServidorSimulado {

    /** Dirección en la que el servidor simulado "escucha". */
    public static final String HOST = "127.0.0.1";

    /** Puerto en el que el servidor simulado "escucha". */
    public static final int PUERTO = 5000;

    private final GestorSala gestorSala;

    /** Conexiones abiertas: id de conexión -> cliente que la abrió. */
    private final Map<Long, IControladorCliente> conexiones;

    private long contadorConexiones;

    public ServidorSimulado() {
        this.gestorSala = new GestorSala(new Partida(1L));
        this.conexiones = new LinkedHashMap<>();
        this.contadorConexiones = 0;
    }

    /**
     * Abre una conexión con el servidor.
     *
     * @param host     Dirección del servidor.
     * @param puerto   Puerto del servidor.
     * @param receptor Cliente que recibirá los avisos del servidor.
     * @return el identificador de la conexión abierta.
     * @throws IOException si la dirección o el puerto no corresponden al servidor.
     */
    public long conectar(String host, int puerto, IControladorCliente receptor) throws IOException {
        boolean direccionValida = HOST.equals(host) || "localhost".equalsIgnoreCase(host);
        if (!direccionValida || puerto != PUERTO) {
            throw new IOException("Connection refused: " + host + ":" + puerto);
        }
        long idConexion = ++contadorConexiones;
        conexiones.put(idConexion, receptor);
        return idConexion;
    }

    /**
     * Recibe la solicitud de conexión de un jugador y avisa a los clientes
     * correspondientes según el resultado (pasos 7 al 10 y 14 al 15).
     */
    public void enviarSolicitudConexion(long idConexion, String nombre) {
        ResultadoConexion resultado = gestorSala.conectarJugador(idConexion, nombre);
        switch (resultado.getTipo()) {
            case ADMITIDO:
                notificarIngreso(resultado);
                break;
            case PENDIENTE:
                // Paso 10: la solicitud se envía al anfitrión
                Jugador anfitrion = gestorSala.getAnfitrion();
                conexiones.get(anfitrion.getIdJugador()).solicitudRecibida(idConexion, nombre);
                break;
            case RECHAZADO:
                rechazar(resultado);
                break;
        }
    }

    /**
     * Recibe la respuesta del anfitrión a una solicitud pendiente (pasos 11 al 15).
     */
    public void enviarRespuestaSolicitud(long idAnfitrion, long idSolicitud, boolean aceptada) {
        ResultadoConexion resultado = gestorSala.responderSolicitud(idAnfitrion, idSolicitud, aceptada);
        if (resultado.getJugador() != null) {
            notificarIngreso(resultado);
        } else {
            rechazar(resultado);
        }
    }

    /**
     * Pasos 14 y 15: envía los datos de la sala al jugador admitido y avisa
     * a los demás jugadores que se unió uno nuevo.
     */
    private void notificarIngreso(ResultadoConexion resultado) {
        Jugador nuevo = resultado.getJugador();
        long idNuevo = resultado.getIdConexionSolicitante();
        List<Jugador> jugadores = gestorSala.getJugadores();

        conexiones.get(idNuevo).ingresoConfirmado(jugadores, gestorSala.getAnfitrion());

        for (Map.Entry<Long, IControladorCliente> conexion : new ArrayList<>(conexiones.entrySet())) {
            if (conexion.getKey() != idNuevo) {
                conexion.getValue().jugadorUnido(nuevo);
            }
        }
    }

    /**
     * Avisa al solicitante que fue rechazado y cierra su conexión.
     */
    private void rechazar(ResultadoConexion resultado) {
        IControladorCliente solicitante = conexiones.remove(resultado.getIdConexionSolicitante());
        if (solicitante != null) {
            solicitante.solicitudRechazada(resultado.getMotivo());
        }
    }

    public GestorSala getGestorSala() {
        return gestorSala;
    }
}
