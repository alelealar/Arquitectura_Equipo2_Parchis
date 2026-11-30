package ENUM;

/**
 * Define los motivos por los que se puede rechazar una solicitud de conexión
 * a una partida. Cada motivo incluye el mensaje que se le muestra al jugador
 * en la pantalla "Solicitud rechazada".
 *
 * @author Equipo 2
 */
public enum MotivoRechazo {

    /**
     * La partida ya tiene el máximo de jugadores permitido.
     */
    SALA_LLENA("La partida está llena"),

    /**
     * La partida ya inició, por lo que no admite nuevos jugadores.
     */
    PARTIDA_EN_CURSO("La partida ya inició"),

    /**
     * Ya existe un jugador con el mismo nombre dentro de la partida.
     */
    NOMBRE_DUPLICADO("Ya hay un jugador con ese nombre"),

    /**
     * El anfitrión decidió no aceptar la solicitud del jugador.
     */
    RECHAZADA_POR_ANFITRION("El anfitrión rechazó tu solicitud");

    private final String mensaje;

    MotivoRechazo(String mensaje) {
        this.mensaje = mensaje;
    }

    /**
     * @return el mensaje que se muestra al jugador cuando es rechazado.
     */
    public String getMensaje() {
        return mensaje;
    }
}
