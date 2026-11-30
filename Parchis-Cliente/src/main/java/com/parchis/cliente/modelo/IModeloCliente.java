package com.parchis.cliente.modelo;

import com.parchis.comunes.dto.ConfiguracionDTO;
public interface IModeloCliente {
    void guardarDatosSalaConfigurada(String idPartida, String infoConexion, ConfiguracionDTO config);
    void confirmarVistaTablero();
    void limpiarPartidaConfigurada();
    void guardarErrorConfiguracion(String mensaje);
    void agregarObservador(IObservador observador);
    void eliminarObservador(IObservador observador);
    void notificarObservadores();
    String getIdPartida();
    String getInfoConexion();
    ConfiguracionDTO getConfig();
    boolean isMostrarTablero();
    String getMensaje();
    boolean isError();
    boolean isPendiente();
    void setPendiente(boolean pendiente);
}
