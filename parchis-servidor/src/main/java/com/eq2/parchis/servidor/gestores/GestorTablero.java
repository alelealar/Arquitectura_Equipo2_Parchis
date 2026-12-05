package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.dtos.FichaDTO;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.servidor.dominio.Partida;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Describe el tablero con DTOs: dónde está cada ficha y cuáles cambiaron tras una jugada.
 */
public class GestorTablero implements IGestorTablero {

    @Override
    public Map<Long, FichaDTO> obtenerFichas(Partida partida) {
        Map<Long, FichaDTO> fichas = new LinkedHashMap<>();
        for (FichaDTO ficha : ConversorFichas.todas(partida)) {
            fichas.put(ficha.getIdFicha(), ficha);
        }
        return fichas;
    }

    @Override
    public List<FichaDTO> compararCambios(Map<Long, FichaDTO> antes, Partida partida, Long idFichaMovida) {
        List<FichaDTO> cambiadas = new ArrayList<>();
        for (FichaDTO actual : ConversorFichas.todas(partida)) {
            FichaDTO anterior = antes.get(actual.getIdFicha());
            if (anterior == null || !mismaPosicion(anterior, actual) || actual.getIdFicha().equals(idFichaMovida)) {
                cambiadas.add(actual);
            }
        }
        return cambiadas;
    }

    @Override
    public List<FichaDTO> obtenerFichasMovibles(Partida partida) {
        if (partida.getTurnoActual() == null || partida.getTurnoActual().getMovimientosPendientes().isEmpty()) {
            return List.of();
        }
        // TODO: incluir las fichas en la base cuando se puedan sacar.
        return partida.getFichasDisponibles().stream()
                .filter(ficha -> ficha.getEstado() != EstadoFicha.EN_BASE)
                .map(ConversorFichas::aDTO)
                .toList();
    }

    private boolean mismaPosicion(FichaDTO a, FichaDTO b) {
        return a.getEstado() == b.getEstado()
                && a.getPasosDados() == b.getPasosDados()
                && Objects.equals(a.getNumeroCasilla(), b.getNumeroCasilla());
    }
}
