package com.eq2.parchis.cliente.control;

import com.eq2.parchis.comunes.dtos.ConfiguracionUsuarioRechazadaDTO;
import com.eq2.parchis.comunes.dtos.UsuarioConfiguradoDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;

/**
 * Define las operaciones de configuración del usuario.
 *
 */
public interface IControlConfigurarUsuario {

    void solicitarConfigurarUsuario(ColorJugador color, String avatar);
    void procesarUsuarioConfigurado(UsuarioConfiguradoDTO dto);
    void procesarConfiguracionUsuarioRechazada(ConfiguracionUsuarioRechazadaDTO dto);
    void asignarPreferenciaVisual(Long idJugador, ColorJugador color);
    void eliminarPreferenciaVisual(Long idJugador);
    void limpiarPreferenciasVisuales();
}