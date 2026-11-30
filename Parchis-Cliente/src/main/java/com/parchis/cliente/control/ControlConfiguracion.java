package com.parchis.cliente.control;

import com.parchis.comunes.bus.IBusEventos;
import com.parchis.comunes.dto.ConfiguracionDTO;
import com.parchis.comunes.eventos.ConfigurarPartidaEvent;
import com.parchis.comunes.eventos.EliminarPartidaEvent;
import com.parchis.cliente.modelo.IModeloCliente;

/** Recibe las acciones de las vistas y envía las solicitudes por el bus. */
public class ControlConfiguracion {
    private IModeloCliente modelo;
    private IBusEventos bus;

    public ControlConfiguracion(IModeloCliente modelo, IBusEventos bus) {
        this.modelo = modelo;
        this.bus = bus;
    }

    public void procesarConfiguracion(String nombreSala, int cantidadFichas, int casillasSeguras, int numDadoSalida) {
        if (modelo.isPendiente() || modelo.getIdPartida() != null) {
            return;
        }
        if (!validarRangos(nombreSala, cantidadFichas, casillasSeguras, numDadoSalida)) {
            modelo.guardarErrorConfiguracion("Escribe un nombre de 1 a 60 caracteres. Fichas: 3–6; seguras: 1–5; dado: 1–6.");
            return;
        }
        ConfiguracionDTO configuracion = new ConfiguracionDTO(nombreSala.trim(),
                cantidadFichas, casillasSeguras, numDadoSalida);
        modelo.setPendiente(true);
        bus.publicar(new ConfigurarPartidaEvent(configuracion));
    }

    private boolean validarRangos(String nombreSala, int cantidadFichas, int casillasSeguras, int numDadoSalida) {
        if (nombreSala == null || nombreSala.trim().isEmpty() || nombreSala.trim().length() > 60) {
            return false;
        }
        if (cantidadFichas < 3 || cantidadFichas > 6) {
            return false;
        }
        if (casillasSeguras < 1 || casillasSeguras > 5) {
            return false;
        }
        if (numDadoSalida < 1 || numDadoSalida > 6) {
            return false;
        }
        return true;
    }

    public void confirmarLecturaExito() {
        modelo.confirmarVistaTablero();
    }

    public void eliminarPartidaConfigurada(String idPartida) {
        if (modelo.isPendiente() || idPartida == null || !idPartida.equals(modelo.getIdPartida())) {
            return;
        }
        modelo.setPendiente(true);
        bus.publicar(new EliminarPartidaEvent(idPartida));
    }
}
