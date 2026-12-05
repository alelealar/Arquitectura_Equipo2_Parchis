package com.eq2.parchis.cliente.Vista;

import com.eq2.parchis.cliente.bus.BusEventosCliente;
import com.eq2.parchis.cliente.control.ControlPartida;
import com.eq2.parchis.cliente.modelo.ModeloCliente;
import com.eq2.parchis.cliente.red.ProxyCliente;
import com.eq2.parchis.cliente.vista.PanelFichas;
import com.eq2.parchis.cliente.vista.VistaPartida;
import com.eq2.parchis.comunes.dtos.EntradaRankingDTO;
import com.eq2.parchis.comunes.dtos.PartidaFinalizadaDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VistaPartidaFinalizadaTest {

    @Test
    void finalizarPartidaMuestraGanadorYRankingYBloqueaControles() throws Exception {
        BusEventosCliente bus = new BusEventosCliente();
        new ProxyCliente(bus);
        ModeloCliente modelo = new ModeloCliente();

        ControlPartida controlador = new ControlPartida(modelo, bus);
        VistaPartida vista = new VistaPartida(controlador, modelo);

        PartidaFinalizadaDTO dto = new PartidaFinalizadaDTO(
                1L,
                10L,
                "Ale",
                List.of(
                        new EntradaRankingDTO(10L, "Ale", "ROJO", 400, 1),
                        new EntradaRankingDTO(20L, "Rival", "AZUL", 120, 2)
                )
        );

        modelo.finalizarPartida(dto);

        JTextArea txtMarcador = obtenerCampo(vista, "txtMarcador", JTextArea.class);
        JButton btnLanzarDado = obtenerCampo(vista, "btnLanzarDado", JButton.class);
        PanelFichas panelFichas = buscarComponente(vista.getContentPane(), PanelFichas.class);
        JPanel panelBotones = obtenerCampo(panelFichas, "panelBotones", JPanel.class);

        assertNotNull(txtMarcador);
        assertTrue(txtMarcador.getText().contains("Ale"));
        assertTrue(txtMarcador.getText().contains("1. Ale - 400 pts"));
        assertTrue(txtMarcador.getText().contains("2. Rival - 120 pts"));

        assertNotNull(btnLanzarDado);
        assertFalse(btnLanzarDado.isEnabled());

        assertNotNull(panelBotones);
        assertEquals(0, panelBotones.getComponentCount());

        vista.dispose();
    }

    private <T> T obtenerCampo(Object objetivo, String nombreCampo, Class<T> tipo) throws Exception {
        Field campo = objetivo.getClass().getDeclaredField(nombreCampo);
        campo.setAccessible(true);
        return tipo.cast(campo.get(objetivo));
    }

    private <T extends Component> T buscarComponente(Container contenedor, Class<T> tipo) {
        for (Component comp : contenedor.getComponents()) {
            if (tipo.isInstance(comp)) {
                return tipo.cast(comp);
            }
            if (comp instanceof Container hijo) {
                T encontrado = buscarComponente(hijo, tipo);
                if (encontrado != null) {
                    return encontrado;
                }
            }
        }
        return null;
    }
}