package com.eq2.parchis.cliente.control;

import com.eq2.parchis.cliente.modelo.IModeloCliente;
import com.eq2.parchis.comunes.bus.IBusEventos;
import com.eq2.parchis.comunes.dtos.*;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.eventos.SolicitarConfigurarUsuarioEvento;

import javax.swing.SwingUtilities;
import java.util.Objects;

/**
 * Gestiona la configuración del usuario y sus
 * preferencias visuales locales.
 */
public class ControlConfigurarUsuario implements IControlConfigurarUsuario {

    private final IModeloCliente modelo;
    private final IBusEventos bus;

    public ControlConfigurarUsuario(IModeloCliente modelo, IBusEventos bus) {
        this.modelo = Objects.requireNonNull(modelo);
        this.bus = Objects.requireNonNull(bus);
    }

    /**
     * Solicita al servidor modificar el color
     * personalizado y avatar del jugador.
     */
    @Override
    public void solicitarConfigurarUsuario(ColorJugador color, String avatar) {
        SolicitudConfigurarUsuarioDTO dto = new SolicitudConfigurarUsuarioDTO(modelo.getIdPartida(), color, avatar);
        bus.publicar(new SolicitarConfigurarUsuarioEvento(dto));
    }

    /**
     * Procesa una configuración aceptada por el servidor.
     */
    @Override
    public void procesarUsuarioConfigurado(UsuarioConfiguradoDTO dto) {
        ejecutarEnEDT(() -> modelo.actualizarUsuarioConfigurado(dto));
    }

    /**
     * Procesa una configuración rechazada por el servidor.
     */
    @Override
    public void procesarConfiguracionUsuarioRechazada(ConfiguracionUsuarioRechazadaDTO dto) {
        ejecutarEnEDT(() -> modelo.registrarConfiguracionUsuarioRechazada(dto));
    }

    /**
     * Asigna un color visual a otro jugador.
     *
     * La modificación solamente afecta al cliente local.
     */
    @Override
    public void asignarPreferenciaVisual(Long idJugador, ColorJugador color) {
        modelo.asignarPreferenciaVisual(idJugador, color);
    }

    /**
     * Elimina la preferencia visual de un jugador.
     */
    @Override
    public void eliminarPreferenciaVisual(Long idJugador) {
        modelo.eliminarPreferenciaVisual(idJugador);
    }

    /**
     * Restablece todas las preferencias visuales.
     */
    @Override
    public void limpiarPreferenciasVisuales() {
        modelo.limpiarPreferenciasVisuales();
    }

    /**
     * Ejecuta una acción en el hilo de eventos de Swing.
     */
    private void ejecutarEnEDT(Runnable accion) {
        if (SwingUtilities.isEventDispatchThread()) {
            accion.run();
        } else {
            SwingUtilities.invokeLater(accion);
        }
    }
}