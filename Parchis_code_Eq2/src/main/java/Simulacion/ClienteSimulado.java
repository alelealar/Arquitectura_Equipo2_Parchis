package Simulacion;

import Controlador.ControlConexion;
import Dominio.ModeloCliente;
import Vista.VistaConexionConsola;

import java.util.Scanner;

/**
 * Cliente simulado (mock): un jugador "virtual" con su propio modelo, controlador
 * y vista de consola. Se usa para representar a los demás jugadores y al anfitrión
 * cuando el usuario prueba el caso de uso desde una sola consola.
 *
 * @author Equipo 2
 */
public class ClienteSimulado {

    private final String nombre;

    private final ModeloCliente modelo;

    private final ControlConexion controlador;

    private final VistaConexionConsola vista;

    /**
     * @param nombre   Nombre de usuario del jugador simulado.
     * @param servidor Servidor al que se conectará.
     * @param entrada  Entrada compartida de consola (por si le toca responder solicitudes).
     */
    public ClienteSimulado(String nombre, ServidorSimulado servidor, Scanner entrada) {
        this.nombre = nombre;
        this.modelo = new ModeloCliente(nombre);
        this.controlador = new ControlConexion(modelo, servidor);
        this.vista = new VistaConexionConsola(modelo, controlador, entrada, "[" + nombre + "]");
        this.modelo.agregarObserver(vista);
    }

    /**
     * Conecta al jugador simulado con el servidor (usa el flujo real del caso de uso).
     */
    public void conectar() {
        controlador.solicitarConexion(ServidorSimulado.HOST, ServidorSimulado.PUERTO);
    }

    /**
     * En modo silencioso la vista no imprime nada y, si el cliente es anfitrión,
     * acepta automáticamente las solicitudes. Sirve para armar la sala de un escenario.
     */
    public void setModoSilencioso(boolean silencioso) {
        vista.setSilenciosa(silencioso);
    }

    /**
     * Tiempo que tarda este cliente en aceptar una solicitud cuando es anfitrión
     * (solo aplica en modo silencioso).
     */
    public void setRetardoAceptacion(long milisegundos) {
        vista.setRetardoRespuestaMs(milisegundos);
    }

    public String getNombre() {
        return nombre;
    }

    public ModeloCliente getModelo() {
        return modelo;
    }
}
