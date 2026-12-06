package com.eq2.parchis.cliente.control;

import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.dtos.*;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.eventos.SolicitarConfigurarUsuarioEvento;

import javax.swing.SwingUtilities;
import java.util.Objects;

/**
 * Comunica las acciones de configuración del usuario
 * con el servidor y el modelo del cliente.
 *
 */
public class ControlConfigurarUsuario implements IControlConfigurarUsuario {

    private final IModeloCliente modelo;
    private final IBusEventos bus;

    public ControlConfigurarUsuario(IModeloCliente modelo, IBusEventos bus) {
        this.modelo = Objects.requireNonNull(modelo);
        this.bus = Objects.requireNonNull(bus);
    }

    @Override
    public void solicitarConfigurarUsuario(ColorJugador color, String avatar) {
        SolicitudConfigurarUsuarioDTO dto = new SolicitudConfigurarUsuarioDTO(
                modelo.getIdPartida(),
                color,
                avatar
        );
        bus.publicar(new SolicitarConfigurarUsuarioEvento(dto));
    }

    @Override
    public void procesarUsuarioConfigurado(UsuarioConfiguradoDTO dto) {
        ejecutarEnEDT(() -> modelo.actualizarUsuarioConfigurado(dto));
    }

    @Override
    public void procesarConfiguracionUsuarioRechazada(ConfiguracionUsuarioRechazadaDTO dto) {
        ejecutarEnEDT(() -> modelo.registrarConfiguracionUsuarioRechazada(dto));
    }

    private void ejecutarEnEDT(Runnable accion) {
        if (SwingUtilities.isEventDispatchThread()) {
            accion.run();
        } else {
            SwingUtilities.invokeLater(accion);
        }
    }
}