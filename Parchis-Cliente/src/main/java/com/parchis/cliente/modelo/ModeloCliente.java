package com.parchis.cliente.modelo;

import com.parchis.comunes.dto.ConfiguracionDTO;
import java.util.ArrayList;

/** Guarda lo que deben mostrar las pantallas. No es la partida del servidor. */
public class ModeloCliente implements IModeloCliente {
    private String idPartida;
    private String infoConexion;
    private ConfiguracionDTO config;
    private boolean mostrarTablero;
    private String mensaje;
    private boolean error;
    private boolean pendiente;
    private ArrayList<IObservador> observadores;

    public ModeloCliente() {
        observadores = new ArrayList<>();
        mensaje = "";
    }

    @Override
    public void guardarDatosSalaConfigurada(String idPartida, String infoConexion, ConfiguracionDTO config) {
        this.idPartida = idPartida;
        this.infoConexion = infoConexion;
        this.config = config;
        mostrarTablero = false;
        pendiente = false;
        error = false;
        mensaje = "La partida ha sido configurada con éxito";
        notificarObservadores();
    }

    @Override
    public void confirmarVistaTablero() {
        if (idPartida != null && !pendiente && !error) {
            mostrarTablero = true;
            mensaje = "";
            notificarObservadores();
        }
    }

    @Override
    public void limpiarPartidaConfigurada() {
        idPartida = null;
        infoConexion = null;
        config = null;
        mostrarTablero = false;
        mensaje = "";
        error = false;
        pendiente = false;
        notificarObservadores();
    }

    @Override
    public void guardarErrorConfiguracion(String mensaje) {
        this.mensaje = mensaje;
        error = true;
        pendiente = false;
        notificarObservadores();
    }

    @Override
    public void setPendiente(boolean pendiente) {
        this.pendiente = pendiente;
        mensaje = "";
        error = false;
        notificarObservadores();
    }

    @Override
    public void agregarObservador(IObservador observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    @Override
    public void eliminarObservador(IObservador observador) {
        observadores.remove(observador);
    }

    @Override
    public void notificarObservadores() {
        for (IObservador observador : observadores) {
            observador.actualizar();
        }
    }

    @Override
    public String getIdPartida() {
        return idPartida;
    }

    @Override
    public String getInfoConexion() {
        return infoConexion;
    }

    @Override
    public ConfiguracionDTO getConfig() {
        return config;
    }

    @Override
    public boolean isMostrarTablero() {
        return mostrarTablero;
    }

    @Override
    public String getMensaje() {
        return mensaje;
    }

    @Override
    public boolean isError() {
        return error;
    }

    @Override
    public boolean isPendiente() {
        return pendiente;
    }
}
