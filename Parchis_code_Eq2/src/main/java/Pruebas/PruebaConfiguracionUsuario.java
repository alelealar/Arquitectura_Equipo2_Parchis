package Pruebas;

import Controlador.ControlPartida;
import Controlador.ControladorConfiguracionUsuario;
import Dominio.ConfiguracionPartida;
import Dominio.Jugador;
import Dominio.Partida;
import ENUM.ColorJugador;
import ENUM.EstadoPartida;
import MocksCUConfigurarUsuario.ServidorConfiguracionMock;
import Modelo.ModeloConfiguracionUsuario;
import Vista.VistaConfiguracionUsuario;
import Vista.VistaJuego;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

/**
 * Prueba funcional del caso de uso Configurar Usuario.
 *
 * @author Equipo 2
 */
public class PruebaConfiguracionUsuario {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            List<Jugador> jugadores = new ArrayList<>();
            jugadores.add(new Jugador(1L, "Oliver", ColorJugador.ROJO, "avatar1.png"));
            jugadores.add(new Jugador(2L, "Vale", ColorJugador.AZUL, "avatar2.png"));
            jugadores.add(new Jugador(3L, null, ColorJugador.AMARILLO, null));
            jugadores.add(new Jugador(4L, "Ale", ColorJugador.VERDE, "avatar4.png"));

            ConfiguracionPartida configuracion = new ConfiguracionPartida(4, 4, 5, 5);

            Partida partida = new Partida(1L, jugadores, configuracion);
            partida.setEstadoPartida(EstadoPartida.EN_ESPERA);

            ServidorConfiguracionMock servidor = new ServidorConfiguracionMock(partida);

            ModeloConfiguracionUsuario modelo = new ModeloConfiguracionUsuario(3L);

            ControladorConfiguracionUsuario controlador = new ControladorConfiguracionUsuario(modelo, servidor);

            VistaConfiguracionUsuario vista = new VistaConfiguracionUsuario(controlador, modelo);


            vista.setAccionConfiguracionGuardada(() -> {
                abrirTablero(partida, modelo);

            });
            vista.mostrarConfiguracion();
        });
    }

    /**
     * Abre el tablero utilizando las preferencias visuales guardadas por el
     * usuario local.
     *
     * @param partida Partida simulada.
     * @param modelo Modelo de configuración del usuario.
     */
    private static void abrirTablero(Partida partida, ModeloConfiguracionUsuario modelo) {
        partida.setEstadoPartida(EstadoPartida.EN_CURSO);
        VistaJuego vistaJuego = new VistaJuego(partida);
        partida.agregarObserver(vistaJuego);
        ControlPartida controlador = new ControlPartida(vistaJuego, partida);
        vistaJuego.setControlador(controlador);
        vistaJuego.aplicarPreferenciasColor(modelo.getPreferenciasColor());
        vistaJuego.setVisible(true);
        vistaJuego.actualizar("INICIO");
    }
}
