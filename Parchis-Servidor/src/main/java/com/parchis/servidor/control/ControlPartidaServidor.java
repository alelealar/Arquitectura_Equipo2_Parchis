package com.parchis.servidor.control;

import com.parchis.comunes.bus.IBusEventos;
import com.parchis.comunes.bus.ISubscriptor;
import com.parchis.comunes.dto.ConfiguracionDTO;
import com.parchis.comunes.eventos.*;
import com.parchis.servidor.dominio.*;

/** Recibe las solicitudes y llama a las clases del dominio. */
public class ControlPartidaServidor implements ISubscriptor {
    private IBusEventos bus;
    private ServidorJuego servidorJuego;
    private String idPropio;
    private boolean desconectado;

    public ControlPartidaServidor(IBusEventos bus, ServidorJuego servidorJuego) {
        this.bus = bus;
        this.servidorJuego = servidorJuego;
    }

    @Override
    public synchronized void onEvent(EventoBase evento) {
        if (desconectado) {
            return;
        }
        try {
            if (evento instanceof ConfigurarPartidaEvent) {
                onEvent((ConfigurarPartidaEvent) evento);
            } else if (evento instanceof EliminarPartidaEvent) {
                onEvent((EliminarPartidaEvent) evento);
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            bus.publicar(new ErrorConfiguracionEvent(ex.getMessage()));
        }
    }

    public void onEvent(ConfigurarPartidaEvent evento) {
        if (idPropio != null) {
            throw new IllegalStateException("Borra tu sala actual antes de crear otra.");
        }
        if (!validarReglasDominio(evento.getConfiguracion())) {
            throw new IllegalArgumentException("Revisa el nombre y los rangos: fichas 3–6, seguras 1–5 y dado 1–6.");
        }

        Partida partida = new Partida();
        String idPartida = partida.crear(evento.getConfiguracion());
        String conexion = servidorJuego.registrarPartidaDisponible(idPartida, partida);
        idPropio = idPartida;
        bus.publicar(new PartidaConfiguradaEvent(idPartida, conexion, partida.getConfig().toDTO()));
    }

    public void onEvent(EliminarPartidaEvent evento) {
        if (idPropio == null || !idPropio.equals(evento.getIdPartida())) {
            throw new IllegalArgumentException("Esta sala no pertenece a tu conexión.");
        }
        Partida partida = servidorJuego.getPartidaDisponible(idPropio);
        if (partida == null) {
            throw new IllegalArgumentException("La sala ya no existe.");
        }

        partida.descartar();
        servidorJuego.darDeBajaPartida(idPropio);
        idPropio = null;
        bus.publicar(new PartidaEliminadaEvent(evento.getIdPartida()));
    }

    public boolean validarReglasDominio(ConfiguracionDTO config) {
        if (config == null || config.getNombreSala() == null) {
            return false;
        }
        try {
            new ConfiguracionPartida(config);
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    public synchronized void desconectar() {
        desconectado = true;
        if (idPropio != null) {
            Partida partida = servidorJuego.getPartidaDisponible(idPropio);
            if (partida != null && partida.getEstadoPartida() == EstadoPartida.EN_ESPERA) {
                partida.descartar();
                servidorJuego.darDeBajaPartida(idPropio);
            }
            idPropio = null;
        }
    }
}
