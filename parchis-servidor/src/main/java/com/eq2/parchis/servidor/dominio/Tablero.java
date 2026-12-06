package com.eq2.parchis.servidor.dominio;

import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoCasillaSalida;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.comunes.enums.ResultadoCasillaDestino;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Representa el tablero principal del juego de Parchís.
 * Mantiene la colección de casillas que componen el circuito y gestiona
 * la lógica de desplazamientos, detección de barreras, rebotes en la meta,
 * incorporación de fichas desde la base y evaluación de casillas de destino.
 *
 */
public class Tablero {

    /** Identificador único del tablero en la base de datos. */
    private Long idTablero;

    /** Número obtenido en el dado requerido para sacar una ficha de la base. */
    private int numeroSalidaBase;

    /** Colección de casillas que forman la estructura completa del tablero. */
    private List<Casilla> casillas;

    public Tablero() {
        this(new ConfiguracionPartida());
    }

    public Tablero(ConfiguracionPartida config) {
        this.casillas = new ArrayList<>();
        ConfiguracionPartida cfg = (config != null) ? config : new ConfiguracionPartida();
        this.numeroSalidaBase = cfg.getValorParaSalirBase();
        inicializarCasillas(cfg.getCasillasSegurasPorAla(), cfg.getNumCasillaSalidaPorAla());
    }

    private void inicializarCasillas(int casillasSegurasPorAla, int numCasillaSalidaPorAla) {
        // limite de casillas seguras
        int segurasValidas = Math.max(1, Math.min(casillasSegurasPorAla, 8));
        int posSalidaAla = Math.max(1, Math.min(numCasillaSalidaPorAla, 17));

        Set<Integer> posicionesSegurasEnAla = new HashSet<>();
        double intervalo = 17.0 / (segurasValidas + 1);
        for (int k = 1; k <= segurasValidas; k++) {
            int posRelativa = (int) Math.round(k * intervalo);
            if (posRelativa == posSalidaAla) {
                posRelativa++;
            }
            posicionesSegurasEnAla.add(posRelativa);
        }

        ColorJugador[] coloresPorAla = {
                ColorJugador.ROJO,
                ColorJugador.AZUL,
                ColorJugador.AMARILLO,
                ColorJugador.VERDE
        };

        for (int i = 1; i <= 68; i++) {
            Long id = (long) i;
            int indiceAla = (i - 1) / 17;
            int posicionEnAla = ((i - 1) % 17) + 1;

            if (posicionEnAla == posSalidaAla) {
                casillas.add(new CasillaSalida(id, 2, i, false, coloresPorAla[indiceAla]));
            } else if (posicionesSegurasEnAla.contains(posicionEnAla)) {
                casillas.add(new CasillaSegura(id, 2, i, false));
            } else {
                casillas.add(new CasillaNormal(id, i, false));
            }
        }
    }

    /**
     * Obtiene el identificador único del tablero.
     *
     * @return ID del tablero.
     */
    public Long getIdTablero() {
        return idTablero;
    }

    /**
     * Asigna o actualiza el identificador único del tablero.
     *
     * @param idTablero Nuevo ID a establecer.
     */
    public void setIdTablero(Long idTablero) {
        this.idTablero = idTablero;
    }

    /**
     * Obtiene la lista de casillas que conforman el circuito del tablero.
     *
     * @return Lista de objetos {@link Casilla}.
     */
    public List<Casilla> getCasillas() {
        return casillas;
    }

    /**
     * Asigna o actualiza la lista de casillas del tablero.
     *
     * @param casillas Nueva lista de casillas a establecer.
     */
    public void setCasillas(List<Casilla> casillas) {
        this.casillas = casillas;
    }

    /**
     * Obtiene el valor del dado requerido para sacar una ficha de la base.
     *
     * @return Número de salida de base.
     */
    public int getNumeroSalidaBase() {
        return numeroSalidaBase;
    }

    /**
     * Define el número necesario en el dado para incorporar una ficha al tablero.
     *
     * @param numeroSalidaBase Valor configurado para salir de la base.
     */
    public void setNumeroSalidaBase(int numeroSalidaBase) {
        this.numeroSalidaBase = numeroSalidaBase;
    }


    public Casilla getCasillaSalidaJugador(Jugador jugador) {
        if (jugador == null) {
            return null;
        }
        for (Casilla casilla : casillas) {
            if (casilla instanceof CasillaSalida salida) {
                if (salida.getColorAsociado() == jugador.getColor()) {
                    return salida;
                }
            }
        }
        return null;
    }

    public EstadoCasillaSalida verificarCasillaSalida(Ficha ficha) {
        CasillaSalida casillaSalida = obtenerCasillaSalida(ficha);
        if (casillaSalida == null || casillaSalida.isHayBarrera() || casillaSalida.getFichas().size() >= 2) {
            return EstadoCasillaSalida.BLOQUEADA;
        }
        if (!casillaSalida.getFichas().isEmpty()) {
            Ficha fichaExistente = casillaSalida.getFichas().get(0);
            if (fichaExistente.getJugador().getColor() != ficha.getJugador().getColor()) {
                return EstadoCasillaSalida.RIVAL;
            }
        }
        return EstadoCasillaSalida.LIBRE;
    }

    public Ficha obtenerFichaRivalEnSalida(Jugador jugador) {
        Casilla casillaSalida = getCasillaSalidaJugador(jugador);
        if (casillaSalida == null) {
            return null;
        }
        for (Ficha ficha : casillaSalida.getFichas()) {
            if (ficha.getJugador().getColor() != jugador.getColor()) {
                return ficha;
            }
        }
        return null;
    }


    public boolean verificarTrayectoriaLibre(Ficha ficha, int valorDado) {
        if (ficha == null || valorDado <= 0) {
            return false;
        }
        if (ficha.getEstado() == EstadoFicha.EN_BASE) {
            if (valorDado == numeroSalidaBase) {
                EstadoCasillaSalida estadoSalida = verificarCasillaSalida(ficha);
                return estadoSalida != EstadoCasillaSalida.BLOQUEADA;
            }
            return false;
        }
        if (ficha.getEstado() == EstadoFicha.EN_TABLERO) {
            if (ficha.getCasillaActual() == null || casillas.isEmpty()) {
                return false;
            }
            int posicionActual = casillas.indexOf(ficha.getCasillaActual());
            if (posicionActual < 0) {
                return false;
            }
            int pasosHastaPasillo = Math.max(0, 63 - ficha.getPasosDados());
            int pasosEnTablero = Math.min(valorDado, pasosHastaPasillo);
            for (int i = 1; i <= pasosEnTablero; i++) {
                int siguientePosicion = (posicionActual + i) % casillas.size();
                Casilla casillaIntermedia = casillas.get(siguientePosicion);
                if (casillaIntermedia.isHayBarrera()) {
                    return false;
                }
            }
            return true;
        }
        if (ficha.getEstado() == EstadoFicha.EN_PASILLO) {
            return true;
        }
        return false;
    }

    /**
     * Coordina el avance general de la ficha comprobando previamente que la trayectoria esté libre.
     *
     * @param ficha Ficha que se desea desplazar.
     * @param valorDado Cantidad de casillas a mover.
     */
    public void procesarAvance(Ficha ficha, int valorDado) {
        if (verificarTrayectoriaLibre(ficha, valorDado)) {
            moverFicha(ficha, valorDado);
        } else {
            if (ficha != null && ficha.getEstado() == EstadoFicha.EN_BASE) {
                System.out.println("El movimiento no es válido: necesitas un " + numeroSalidaBase + " en el dado para salir de la base.");
            } else {
                System.out.println("El movimiento no es válido: hay una barrera bloqueando el paso.");
            }
        }
    }

    public void aplicarMovimientoConRebote(Ficha ficha, int valorDado) {
        if (ficha == null || ficha.getEstado() != EstadoFicha.EN_PASILLO || valorDado <= 0) {
            return;
        }
        int limiteMeta = 8;
        int posicionActual = ficha.getPasosDados();
        int pasosFaltantes = limiteMeta - posicionActual;
        if (valorDado == pasosFaltantes) {
            ficha.setPasosDados(limiteMeta);
            CasillaMeta meta = new CasillaMeta(ficha.getJugador().getColor());
            ficha.cambiarPosicion(meta);
            ficha.cambiarEstado(EstadoFicha.EN_META);
        } else {
            int recorrido = posicionActual + valorDado;
            int nuevaPosicion = recorrido % (2 * limiteMeta);
            if (nuevaPosicion > limiteMeta) {
                nuevaPosicion = 2 * limiteMeta - nuevaPosicion;
            }
            ficha.setPasosDados(nuevaPosicion);
        }
    }

    /**
     * Desplaza la ficha a lo largo del juego según su estado actual (EN_BASE, EN_TABLERO o EN_PASILLO).
     *
     * @param ficha Ficha que realizará el movimiento.
     * @param pasosAvanzar Cantidad de posiciones a desplazar.
     */
    public void moverFicha(Ficha ficha, int pasosAvanzar) {
        if (ficha == null || ficha.getEstado() == EstadoFicha.EN_META) {
            return;
        }

        switch (ficha.getEstado()) {
            case EN_BASE:
                if (pasosAvanzar == numeroSalidaBase) {
                    incorporarFichaAlTablero(ficha);
                }
                break;

            case EN_TABLERO:
                int pasosTotales = ficha.getPasosDados() + pasosAvanzar;
                if (pasosTotales > 63) {
                    int pasosEnPasillo = pasosTotales - 63;
                    actualizarPosicion(ficha, null);
                    ficha.cambiarEstado(EstadoFicha.EN_PASILLO);
                    ficha.setPasosDados(0);
                    aplicarMovimientoConRebote(ficha, pasosEnPasillo);
                } else {
                    Casilla casillaDestino = calcularPosicion(ficha, pasosAvanzar);
                    if (casillaDestino != null) {
                        actualizarPosicion(ficha, casillaDestino);
                        ficha.setPasosDados(pasosTotales);
                    }
                }
                break;

            case EN_PASILLO:
                aplicarMovimientoConRebote(ficha, pasosAvanzar);
                break;

            default:
                break;
        }
    }

    public void incorporarFichaAlTablero(Ficha ficha) {
        if (ficha == null || ficha.getEstado() != EstadoFicha.EN_BASE) {
            return;
        }
        CasillaSalida casillaSalida = obtenerCasillaSalida(ficha);
        EstadoCasillaSalida estadoSalida = verificarCasillaSalida(ficha);
        if (casillaSalida == null || estadoSalida == EstadoCasillaSalida.BLOQUEADA) {
            return;
        }
        actualizarPosicion(ficha, casillaSalida);
        ficha.cambiarEstado(EstadoFicha.EN_TABLERO);
        ficha.setPasosDados(0);
        if (!casillaSalida.getFichas().contains(ficha)) {
            casillaSalida.getFichas().add(ficha);
        }
        casillaSalida.setHayBarrera(estadoSalida != EstadoCasillaSalida.RIVAL && casillaSalida.getFichas().size() >= 2);
    }

    /**
     * Registra el arribo de una ficha a la casilla de meta, cambiando su estado
     * y removiendo su asignación de casilla.
     *
     * @param fichaLlegada Ficha que alcanzó la meta.
     */
    public void moverAMeta(Ficha fichaLlegada) {
        if (fichaLlegada == null) return;
        fichaLlegada.cambiarEstado(EstadoFicha.EN_META);
        fichaLlegada.cambiarPosicion(null);
    }

    /**
     * Envía la ficha indicada de regreso a la base inicial y reinicia su conteo de pasos.
     *
     * @param ficha Ficha que retornará a la base.
     */
    public void regresarFichaBase(Ficha ficha) {
        if (ficha == null) return;
        if (ficha.getCasillaActual() != null) {
            ficha.getCasillaActual().getFichas().remove(ficha);
            if (ficha.getCasillaActual().getFichas().size() < 2) {
                ficha.getCasillaActual().setHayBarrera(false);
            }
        }
        ficha.cambiarEstado(EstadoFicha.EN_BASE);
        ficha.cambiarPosicion(null);
        ficha.setPasosDados(0);
    }

    public ResultadoCasillaDestino evaluarCasillaDestino(Casilla casillaDestino, Ficha fichaMoviendose) {
        if (casillaDestino == null || fichaMoviendose == null) {
            return ResultadoCasillaDestino.NORMAL;
        }
        List<Ficha> fichasEnCasilla = casillaDestino.getFichas();
        if (casillaDestino instanceof CasillaMeta) {
            if (!fichasEnCasilla.contains(fichaMoviendose)) {
                fichasEnCasilla.add(fichaMoviendose);
            }
            return ResultadoCasillaDestino.META;
        }
        if (casillaDestino instanceof CasillaSegura || casillaDestino instanceof CasillaSalida) {
            if (!fichasEnCasilla.contains(fichaMoviendose)) {
                fichasEnCasilla.add(fichaMoviendose);
            }
            casillaDestino.setHayBarrera(fichasEnCasilla.size() >= 2);
            return ResultadoCasillaDestino.NORMAL;
        }
        if (casillaDestino instanceof CasillaNormal) {
            Ficha fichaRival = obtenerFichaRivalEnCasilla(casillaDestino, fichaMoviendose);
            if (!fichasEnCasilla.contains(fichaMoviendose)) {
                fichasEnCasilla.add(fichaMoviendose);
            }
            if (fichaRival != null) {
                return ResultadoCasillaDestino.CAPTURA;
            }
            casillaDestino.setHayBarrera(fichasEnCasilla.size() >= 2);
        }
        return ResultadoCasillaDestino.NORMAL;
    }

    /**
     * Actualiza la casilla asignada a la ficha e incrementa en uno el conteo de pasos recorridos.
     *
     * @param ficha Ficha a actualizar.
     * @param nuevaCasilla Casilla de destino asignada.
     */
    public void actualizarPosicion(Ficha ficha, Casilla nuevaCasilla) {
        if (ficha == null)
            return;

        Casilla casillaAnterior = ficha.getCasillaActual();
        if (casillaAnterior != null) {
            casillaAnterior.getFichas().remove(ficha);
            if (casillaAnterior.getFichas().size() < 2) {
                casillaAnterior.setHayBarrera(false);
            }
        }
        ficha.cambiarPosicion(nuevaCasilla);
    }


    /**
     * Calcula la casilla de destino correspondiente a partir de la posición actual de la ficha y los pasos a avanzar.
     *
     * @param ficha Ficha que se desplazará.
     * @param pasosAvanzar Puntos del dado a recorrer.
     * @return La objeto {@link Casilla} de destino calculada, o {@code null} si los parámetros son inválidos.
     */
    public Casilla calcularPosicion(Ficha ficha, int pasosAvanzar) {
        if (ficha == null || ficha.getCasillaActual() == null || casillas.isEmpty()) {
            return null;
        }
        int posicionActual = casillas.indexOf(ficha.getCasillaActual());
        int nuevaPosicion = (posicionActual + pasosAvanzar) % casillas.size();
        return casillas.get(nuevaPosicion);
    }

    /**
     * Busca y obtiene una ficha perteneciente a un jugador rival dentro de la casilla especificada.
     *
     * @param casilla Casilla en la que se evaluará la presencia de fichas oponentes.
     * @param fichaAtacante Ficha del jugador en turno que ingresa o cae en la casilla.
     * @return El objeto {@link Ficha} del rival encontrado, o {@code null} si la casilla no contiene fichas enemigas.
     */
    public Ficha obtenerFichaRivalEnCasilla(Casilla casilla, Ficha fichaAtacante) {
        if (casilla == null || fichaAtacante == null) return null;
        for (Ficha f : casilla.getFichas()) {
            if (!f.getJugador().getColor().equals(fichaAtacante.getJugador().getColor())) {
                return f;
            }
        }
        return null;
    }

    public void incorporarFicha(Ficha ficha) {
        incorporarFichaAlTablero(ficha);
    }

    private CasillaSalida obtenerCasillaSalida(Ficha ficha) {
        if (ficha == null || ficha.getJugador() == null) {
            return null;
        }
        Casilla casilla = getCasillaSalidaJugador(ficha.getJugador());
        if (casilla instanceof CasillaSalida salida) {
            return salida;
        }
        return null;
    }

}
