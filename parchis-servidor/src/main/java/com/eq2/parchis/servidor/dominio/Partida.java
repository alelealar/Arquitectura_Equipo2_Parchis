package com.eq2.parchis.servidor.dominio;

import com.eq2.parchis.servidor.Dados.DadoAleatorio;
import com.eq2.parchis.servidor.Dados.IDado;
import com.eq2.parchis.comunes.enums.EstadoCasillaSalida;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.comunes.enums.EstadoPartida;
import com.eq2.parchis.comunes.enums.ResultadoCasillaDestino;

import java.util.*;

/**
 * Entidad principal del dominio que orquesta el flujo completo de una partida de Parchís.
 * Controla el ciclo de vida del juego, los turnos de los participantes, el lanzamiento
 * de dados, las reglas de negocio (capturas, penalizaciones por seises y bonificaciones)
 * y el cálculo de la puntuación en el marcador.
 *
 */
public class Partida {

    /** Identificador único de la partida. */
    private Long idPartida;

    /** Estado actual en el que se encuentra la partida (EN_ESPERA, EN_CURSO, FINALIZADA). */
    private EstadoPartida estadoPartida;

    /** Cantidad de votos registrados por los jugadores para iniciar la partida. */
    private int votosInicio;

    /** Índice del jugador activo dentro de la lista de orden de juego. */
    private int indiceJugadorActual;

    /** Lista ordenada con los jugadores que participan en la partida. */
    private List<Jugador> ordenJugadores;

    /** Mapa que almacena la puntuación acumulada de cada jugador. */
    private Map<Jugador, Integer> marcador;

    /** Objeto que gestiona las acciones del turno actual. */
    private Turno turnoActual;

    /** Tablero de juego asociado a la partida (Composición 1..1). */
    private Tablero tablero;

    /** Configuración personalizada de la partida (Composición 1..1). */
    private ConfiguracionPartida configuracionPartida;

    /** Indica si el jugador en turno ha obtenido un turno extra. */
    private boolean turnoExtra;

    /** Resultado del último lanzamiento de dado realizado. */
    private int resultadoDado;

    private List<Ficha> fichasDisponibles;

    /** Indica si hay un bono de 20 por captura pendiente de ser usado. */
    private boolean bonoCapturaPendiente;

    /** Indica si el último bono de 20 por captura se perdió por falta de movimiento válido. */
    private boolean bonoCapturaPerdido;

    /** Indica si el bono de 10 por llegar a la meta espera que el jugador elija una ficha. */
    private boolean bonoMetaPendiente;

    /** Indica si el bono de 10 no pudo usarse porque ninguna ficha tenía movimiento válido. */
    private boolean bonoMetaPerdido;

    private final IDado dado;

    // Máximo de jugadores en la sala.
    public static final int MAX_JUGADORES = 4;

    // Jugador que creó la sala.
    private Jugador anfitrion;

    public Partida(Long idPartida) {
        this(idPartida, new ArrayList<>(),
                new ConfiguracionPartida(), new DadoAleatorio());
    }

    public Partida(Long idPartida, List<Jugador> jugadores) {
        this(idPartida, jugadores,
                new ConfiguracionPartida(), new DadoAleatorio());
    }

    public Partida(Long idPartida, List<Jugador> jugadores,
                   ConfiguracionPartida configuracion) {

        this(idPartida, jugadores, configuracion, new DadoAleatorio());
    }

    public Partida(Long idPartida, List<Jugador> jugadores,
                   ConfiguracionPartida configuracion, IDado dado) {

        this.idPartida = idPartida;
        this.estadoPartida = EstadoPartida.EN_ESPERA;
        this.votosInicio = 0;
        this.indiceJugadorActual = 0;
        this.turnoExtra = false;
        this.resultadoDado = 0;

        this.configuracionPartida = configuracion != null
                ? configuracion : new ConfiguracionPartida();

        this.tablero = new Tablero(this.configuracionPartida);

        this.ordenJugadores = jugadores != null
                ? new ArrayList<>(jugadores) : new ArrayList<>();

        this.marcador = new HashMap<>();
        this.dado = Objects.requireNonNull(dado);
        this.fichasDisponibles = new LinkedList<>();
        this.turnoActual = null;
    }

    /**
     * Inicializa las fichas, el marcador y el primer turno
     * de la partida con los jugadores registrados.
     */
    public void iniciarPartida() {
        if (estadoPartida != EstadoPartida.EN_ESPERA) {
            throw new IllegalStateException("La partida no se encuentra en espera");
        }
        if (ordenJugadores.size() < 2 || ordenJugadores.size() > 4) {
            throw new IllegalStateException("Se requieren entre 2 y 4 jugadores");
        }
        marcador.clear();
        long contadorIdFicha = 1L;
        for (Jugador jugador : ordenJugadores) {
            marcador.put(jugador, 0);
            List<Ficha> fichasJugador = new ArrayList<>();
            for (int i = 0; i < configuracionPartida.getFichasPorJugador(); i++) {
                Ficha ficha = new Ficha(contadorIdFicha++, jugador);
                fichasJugador.add(ficha);
            }
            jugador.setFichas(fichasJugador);
        }
        this.indiceJugadorActual = 0;
        this.turnoActual = new Turno(ordenJugadores.get(0));
        this.turnoExtra = false;
        this.resultadoDado = 0;
        this.fichasDisponibles.clear();
        this.estadoPartida = EstadoPartida.EN_CURSO;
    }

    public int lanzarDado() {
        if (estadoPartida != EstadoPartida.EN_CURSO || turnoActual == null || turnoActual.getLanzamientosPendientes() < 1
                || !turnoActual.getMovimientosPendientes().isEmpty()) {
            return 0;
        }
        resultadoDado = dado.lanzar();
        turnoActual.registrarLanzamiento();
        if (resultadoDado == 6 && turnoActual.getLanzamientosRealizados() >= Turno.MAX_LANZAMIENTOS) {
            Ficha ultimaFicha = turnoActual.getUltimaFichaMovida();
            if (ultimaFicha != null && tablero != null) {
                tablero.regresarFichaBase(ultimaFicha);
            }
            turnoActual.cancelarTurno();
            fichasDisponibles.clear();
            gestionarSiguienteTurno();
            return resultadoDado;
        }
        turnoActual.agregarMovimiento(resultadoDado);
        if (resultadoDado == 6) {
            otorgarTurnoExtra();
        } else {
            this.turnoExtra = false;
        }
        calcularMovimientosDisponibles(resultadoDado);
        return resultadoDado;
    }

    public void gestionarSiguienteTurno() {
        if (estadoPartida != EstadoPartida.EN_CURSO || turnoActual == null || ordenJugadores.isEmpty()) {
            return;
        }
        if (!turnoActual.tieneAccionesPendientes()) {
            indiceJugadorActual = (indiceJugadorActual + 1) % ordenJugadores.size();
            Jugador siguienteJugador = ordenJugadores.get(indiceJugadorActual);
            turnoActual.reiniciarTurno(siguienteJugador);
            this.turnoExtra = false;
            this.fichasDisponibles.clear();
        }
    }

    public void otorgarTurnoExtra() {
        this.turnoExtra = true;
        if (turnoActual != null) {
            turnoActual.bonificarLanzamiento();
        }
    }

    public void calcularFichasBono(int distancia) {
        if (turnoActual != null && distancia > 0) {
            turnoActual.getMovimientosPendientes().add(distancia);
        }
    }

    public void aplicarBono(int extra) {
        calcularFichasBono(extra);
    }

    public void aplicarCaptura(Ficha fichaRival) {
        if (fichaRival == null) {
            return;
        }

        this.bonoCapturaPerdido = false;
        this.bonoMetaPerdido = false;
        this.bonoCapturaPendiente = false;

        if (tablero != null) {
            tablero.regresarFichaBase(fichaRival);
        }
        final int valorBonoCaptura = 20;
        if (turnoActual != null) {
            turnoActual.agregarMovimiento(valorBonoCaptura);
        }

        boolean hayFichaConBono = false;
        if (turnoActual != null && turnoActual.getJugadorActual() != null
                && turnoActual.getJugadorActual().getFichas() != null && tablero != null) {
            for (Ficha ficha : turnoActual.getJugadorActual().getFichas()) {
                if (ficha != null && ficha.getEstado() != EstadoFicha.EN_META
                        && ficha.getEstado() != EstadoFicha.EN_BASE
                        && tablero.verificarTrayectoriaLibre(ficha, valorBonoCaptura)) {
                    hayFichaConBono = true;
                    break;
                }
            }
        }

        if (hayFichaConBono) {
            this.bonoCapturaPendiente = true;
            this.fichasDisponibles = new ArrayList<>();
            if (turnoActual != null && turnoActual.getJugadorActual() != null
                    && turnoActual.getJugadorActual().getFichas() != null) {
                for (Ficha ficha : turnoActual.getJugadorActual().getFichas()) {
                    if (ficha != null && ficha.getEstado() != EstadoFicha.EN_META
                            && ficha.getEstado() != EstadoFicha.EN_BASE
                            && tablero.verificarTrayectoriaLibre(ficha, valorBonoCaptura)) {
                        this.fichasDisponibles.add(ficha);
                    }
                }
            }
        } else {
            if (turnoActual != null) {
                turnoActual.getMovimientosPendientes().remove(Integer.valueOf(valorBonoCaptura));
            }
            this.bonoCapturaPerdido = true;
            if (turnoActual != null && !turnoActual.tieneAccionesPendientes()) {
                gestionarSiguienteTurno();
            }
        }

    }

    public void aplicarPenalizacion(Ficha ficha) {
        if (ficha == null) return;
        if (tablero != null) {
            tablero.regresarFichaBase(ficha);
        }
    }

    public void calcularMovimientosDisponibles(int resultadoDado) {
        this.fichasDisponibles = new ArrayList<>();
        if (turnoActual == null || tablero == null) {
            return;
        }
        Jugador jugadorActual = turnoActual.getJugadorActual();
        if (jugadorActual == null || jugadorActual.getFichas() == null) {
            return;
        }
        for (Ficha ficha : jugadorActual.getFichas()) {
            if (ficha == null || ficha.getEstado() == EstadoFicha.EN_META) {
                continue;
            }
            switch (ficha.getEstado()) {
                case EN_BASE:

                    EstadoCasillaSalida estadoSalida = tablero.verificarCasillaSalida(ficha);
                    if (resultadoDado == tablero.getNumeroSalidaBase() && estadoSalida != EstadoCasillaSalida.BLOQUEADA) {
                        this.fichasDisponibles.add(ficha);
                    }
                    break;

                case EN_TABLERO:
                    if (tablero.verificarTrayectoriaLibre(ficha, resultadoDado)) {
                        this.fichasDisponibles.add(ficha);
                    }
                    break;

                case EN_PASILLO:
                    this.fichasDisponibles.add(ficha);
                    break;

                default:
                    break;
            }
        }
        if (this.fichasDisponibles.isEmpty()) {
            turnoActual.aplicarMovimiento(resultadoDado);
            if (!turnoActual.tieneAccionesPendientes()) {
                gestionarSiguienteTurno();
            }
        }
    }

    public void registrarLlegadaMeta(Ficha fichaLlegada) {
        if (fichaLlegada == null || turnoActual == null) {
            return;
        }
        if (tablero != null) {
            tablero.moverAMeta(fichaLlegada);
        }
        evaluarFinPartida();
        if (estadoPartida == EstadoPartida.FINALIZADA) {
            calcularPosiciones();
            calcularYGuardarEnMarcador();
            fichasDisponibles.clear();
            return;
        }
        bonoMetaPendiente = false;
        bonoMetaPerdido = false;
        aplicarBono(10);
        calcularMovimientosDisponibles(10);
        if (turnoActual != null && turnoActual.getMovimientosPendientes().contains(10)
                && !fichasDisponibles.isEmpty()) {
            bonoMetaPendiente = true;
        } else {
            bonoMetaPerdido = true;
        }
    }

    public void evaluarFinPartida() {
        if (turnoActual == null) return;
        Jugador actual = turnoActual.getJugadorActual();
        if (actual == null || actual.getFichas() == null) return;

        int fichasEnMeta = 0;
        for (Ficha f : actual.getFichas()) {
            if (f.getEstado() == EstadoFicha.EN_META) {
                fichasEnMeta++;
            }
        }

        if (fichasEnMeta == actual.getFichas().size()) {
            this.estadoPartida = EstadoPartida.FINALIZADA;
        }
    }

    public void calcularYGuardarEnMarcador() {
        for (Jugador jugador : ordenJugadores) {
            int puntajeTotal = 0;
            if (jugador.getFichas() != null) {
                for (Ficha ficha : jugador.getFichas()) {
                    if (ficha.getEstado() == EstadoFicha.EN_META) {
                        puntajeTotal += 100;
                    } else if (ficha.getEstado() == EstadoFicha.EN_TABLERO) {
                        puntajeTotal += ficha.getPasosDados();
                    }
                }
            }
            marcador.put(jugador, puntajeTotal);
        }
    }

    public void verificarPartidaFinalizada() {
        evaluarFinPartida();

        if (this.estadoPartida == EstadoPartida.FINALIZADA) {
            calcularPosiciones();
            calcularYGuardarEnMarcador();
        } else {
            if (!turnoActual.tieneAccionesPendientes()) {
                gestionarSiguienteTurno();
            }
        }
    }

    public void incorporarFichaATablero(Long idFicha) {

        if (estadoPartida != EstadoPartida.EN_CURSO) {
            throw new IllegalStateException("La partida no se encuentra en curso.");
        }
        if (turnoActual == null || tablero == null) {
            throw new IllegalStateException("No existe un turno o tablero activo.");
        }
        int valorSalida = tablero.getNumeroSalidaBase();
        Jugador jugadorActual = turnoActual.getJugadorActual();
        if (jugadorActual == null || jugadorActual.getFichas() == null) {
            throw new IllegalStateException("No existe un jugador en turno.");
        }
        Ficha fichaElegida = null;
        for (Ficha ficha : jugadorActual.getFichas()) {
            if (Objects.equals(ficha.getIdFicha(), idFicha)) {
                fichaElegida = ficha;
                break;
            }
        }
        if (fichaElegida == null) {
            throw new IllegalStateException("La ficha no pertenece al jugador en turno.");
        }
        if (fichaElegida.getEstado() != EstadoFicha.EN_BASE) {
            throw new IllegalStateException("La ficha no se encuentra en la base.");
        }
        EstadoCasillaSalida resultadoCasilla = tablero.verificarCasillaSalida(fichaElegida);
        if (resultadoCasilla == EstadoCasillaSalida.BLOQUEADA) {
            throw new IllegalStateException("La casilla de salida está bloqueada.");
        }
        if (!turnoActual.getMovimientosPendientes().contains(valorSalida)) {
            throw new IllegalStateException("Se necesita un " + valorSalida + " para sacar una ficha de la base.");
        }
        tablero.procesarAvance(fichaElegida, valorSalida);
        if (fichaElegida.getEstado() != EstadoFicha.EN_TABLERO) {
            throw new IllegalStateException("No fue posible incorporar la ficha.");
        }
        turnoActual.aplicarMovimiento(valorSalida);
        turnoActual.setUltimaFichaMovida(fichaElegida);
        fichasDisponibles.clear();
        Ficha fichaRival = null;
        if (resultadoCasilla == EstadoCasillaSalida.RIVAL && fichaElegida.getCasillaActual() != null) {
            fichaRival = tablero.obtenerFichaRivalEnCasilla(fichaElegida.getCasillaActual(), fichaElegida
            );
        }
        if (fichaRival != null) {
            aplicarCaptura(fichaRival);
        }
        if (turnoActual.getJugadorActual() == jugadorActual) {
            if (!turnoActual.getMovimientosPendientes().isEmpty()) {
                int siguienteMovimiento = turnoActual.getMovimientosPendientes().get(0);
                calcularMovimientosDisponibles(siguienteMovimiento);
            } else if (!turnoActual.tieneAccionesPendientes()) {
                gestionarSiguienteTurno();
            }
        }
    }

    public void calcularPosiciones() {
        if (this.estadoPartida == EstadoPartida.FINALIZADA) {
            for (Jugador j : ordenJugadores) {
                if (j.getFichas() != null) {
                    for (Ficha f : j.getFichas()) {
                        f.getPasosDados();
                    }
                }
            }
            return;
        }

        if (tablero != null && turnoActual != null && !turnoActual.getMovimientosPendientes().isEmpty()) {
            int valorDado = turnoActual.getMovimientosPendientes().get(0);
            calcularMovimientosDisponibles(valorDado);
        }
    }

    public void solicitarMovimiento(int idFicha) {
        if (estadoPartida != EstadoPartida.EN_CURSO || turnoActual == null || tablero == null || turnoActual.getMovimientosPendientes().isEmpty()) {
            return;
        }
        Jugador jugadorActual = turnoActual.getJugadorActual();
        if (jugadorActual == null || jugadorActual.getFichas() == null) {
            return;
        }
        Ficha fichaAMover = jugadorActual.getFichas().stream()
                .filter(f -> Objects.equals(f.getIdFicha(), (long) idFicha))
                .findFirst()
                .orElse(null);
        if (fichaAMover == null || fichaAMover.getEstado() == EstadoFicha.EN_META) {
            return;
        }

        this.bonoCapturaPerdido = false;
        this.bonoMetaPerdido = false;

        int valorBono = bonoCapturaPendiente && turnoActual.getMovimientosPendientes().contains(20)
                ? 20
                : bonoMetaPendiente && turnoActual.getMovimientosPendientes().contains(10) ? 10 : 0;
        if (valorBono > 0) {
            if (fichaAMover.getEstado() == EstadoFicha.EN_BASE || !tablero.verificarTrayectoriaLibre(fichaAMover, valorBono)) {
                return;
            }
            if (fichaAMover.getEstado() == EstadoFicha.EN_PASILLO) {
                tablero.aplicarMovimientoConRebote(fichaAMover, valorBono);
            } else {
                tablero.procesarAvance(fichaAMover, valorBono);
            }
            turnoActual.setUltimaFichaMovida(fichaAMover);
            turnoActual.getMovimientosPendientes().remove(Integer.valueOf(valorBono));
            this.bonoCapturaPendiente = valorBono == 20 && turnoActual.getMovimientosPendientes().contains(20);
            this.bonoMetaPendiente = valorBono == 10 && turnoActual.getMovimientosPendientes().contains(10);

            Casilla casillaDestino = fichaAMover.getCasillaActual();
            ResultadoCasillaDestino estadoCasilla = tablero.evaluarCasillaDestino(casillaDestino, fichaAMover);
            if (estadoCasilla == ResultadoCasillaDestino.CAPTURA) {
                Ficha fichaRival = tablero.obtenerFichaRivalEnCasilla(casillaDestino, fichaAMover);
                aplicarCaptura(fichaRival);
            } else if (estadoCasilla == ResultadoCasillaDestino.META || fichaAMover.getEstado() == EstadoFicha.EN_META) {
                registrarLlegadaMeta(fichaAMover);
            } else if (!turnoActual.tieneAccionesPendientes()) {
                gestionarSiguienteTurno();
            }
            return;
        }

        if (fichaAMover.getEstado() == EstadoFicha.EN_BASE) {
            incorporarFichaATablero(fichaAMover.getIdFicha());
            return;
        }
        int valorDado = turnoActual.getMovimientosPendientes().get(0);
        if (!tablero.verificarTrayectoriaLibre(fichaAMover, valorDado)) {
            return;
        }
        if (fichaAMover.getEstado() == EstadoFicha.EN_PASILLO) {
            tablero.aplicarMovimientoConRebote(fichaAMover, valorDado);
        } else {
            tablero.procesarAvance(fichaAMover, valorDado);
        }
        turnoActual.setUltimaFichaMovida(fichaAMover);
        turnoActual.aplicarMovimiento(valorDado);
        Casilla casillaDestino = fichaAMover.getCasillaActual();
        ResultadoCasillaDestino estadoCasilla = tablero.evaluarCasillaDestino(casillaDestino, fichaAMover);
        if (estadoCasilla == ResultadoCasillaDestino.CAPTURA) {
            Ficha fichaRival = tablero.obtenerFichaRivalEnCasilla(casillaDestino, fichaAMover);
            aplicarCaptura(fichaRival);
        } else if (estadoCasilla == ResultadoCasillaDestino.META || fichaAMover.getEstado() == EstadoFicha.EN_META) {
            registrarLlegadaMeta(fichaAMover);
        } else if (!turnoActual.tieneAccionesPendientes()) {
            gestionarSiguienteTurno();
        }
    }

    public Long getIdPartida() {
        return idPartida;
    }

    public void setIdPartida(Long idPartida) {
        this.idPartida = idPartida;
    }

    public EstadoPartida getEstadoPartida() {
        return estadoPartida;
    }

    public void setEstadoPartida(EstadoPartida estadoPartida) {
        this.estadoPartida = estadoPartida;
    }

    public int getVotosInicio() {
        return votosInicio;
    }

    public void setVotosInicio(int votosInicio) {
        this.votosInicio = votosInicio;
    }

    public int getIndiceJugadorActual() {
        return indiceJugadorActual;
    }

    public void setIndiceJugadorActual(int indiceJugadorActual) {
        this.indiceJugadorActual = indiceJugadorActual;
    }

    public List<Jugador> getOrdenJugadores() {
        return ordenJugadores;
    }

    public void setOrdenJugadores(List<Jugador> ordenJugadores) {
        this.ordenJugadores = ordenJugadores;
    }

    public Map<Jugador, Integer> getMarcador() {
        return marcador;
    }

    public void setMarcador(Map<Jugador, Integer> marcador) {
        this.marcador = marcador;
    }

    public List<Ficha> getFichasDisponibles() {
        return fichasDisponibles;
    }

    public void setFichasDisponibles(List<Ficha> fichas) {
        this.fichasDisponibles = fichas;
    }

    public Turno getTurnoActual() {
        return turnoActual;
    }

    public void setTurnoActual(Turno turnoActual) {
        this.turnoActual = turnoActual;
    }

    public Tablero getTablero() {
        return tablero;
    }

    public void setTablero(Tablero tablero) {
        this.tablero = tablero;
    }

    public ConfiguracionPartida getConfiguracionPartida() {
        return configuracionPartida;
    }

    public void setConfiguracionPartida(ConfiguracionPartida configuracionPartida) {
        if (estadoPartida != EstadoPartida.EN_ESPERA) {
            throw new IllegalStateException("La configuración solo se puede cambiar antes de iniciar.");
        }
        this.configuracionPartida = Objects.requireNonNull(configuracionPartida);
        this.tablero = new Tablero(configuracionPartida);
    }

    public boolean isTurnoExtra() {
        return turnoExtra;
    }

    public void setTurnoExtra(boolean turnoExtra) {
        this.turnoExtra = turnoExtra;
    }

    public int getResultadoDado() {
        return resultadoDado;
    }

    public void setResultadoDado(int resultadoDado) {
        this.resultadoDado = resultadoDado;
    }

    public boolean isBonoCapturaPerdido() {
        return bonoCapturaPerdido;
    }

    public void setBonoCapturaPerdido(boolean bonoCapturaPerdido) {
        this.bonoCapturaPerdido = bonoCapturaPerdido;
    }

    public boolean isBonoCapturaPendiente() {
        return bonoCapturaPendiente;
    }

    public void setBonoCapturaPendiente(boolean bonoCapturaPendiente) {
        this.bonoCapturaPendiente = bonoCapturaPendiente;
    }

    public boolean isBonoMetaPendiente() {
        return bonoMetaPendiente;
    }

    public boolean isBonoMetaPerdido() {
        return bonoMetaPerdido;
    }

    // Altas de jugadores en la sala, antes de iniciar.

    public void agregarJugador(Jugador jugador) {
        Objects.requireNonNull(jugador);
        if (estadoPartida != EstadoPartida.EN_ESPERA) {
            throw new IllegalStateException("La partida ya inició.");
        }
        if (ordenJugadores.size() >= MAX_JUGADORES) {
            throw new IllegalStateException("La sala está llena.");
        }
        if (existeNombre(jugador.getNombre())) {
            throw new IllegalStateException("El nombre ya está en uso.");
        }
        ordenJugadores.add(jugador);
    }

    public void removerJugador(Jugador jugador) {
        if (estadoPartida != EstadoPartida.EN_ESPERA) {
            throw new IllegalStateException("La partida ya inició.");
        }
        ordenJugadores.remove(jugador);
        if (jugador != null && jugador.equals(anfitrion)) {
            anfitrion = null;
        }
    }

    // Compara sin distinguir mayúsculas ni espacios en los extremos.
    public boolean existeNombre(String nombre) {
        if (nombre == null) {
            return false;
        }
        String buscado = nombre.trim();
        return ordenJugadores.stream()
                .anyMatch(j -> j.getNombre() != null && j.getNombre().trim().equalsIgnoreCase(buscado));
    }

    public List<Jugador> getJugadores() {
        return Collections.unmodifiableList(ordenJugadores);
    }

    public Jugador getAnfitrion() {
        return anfitrion;
    }

    public void setAnfitrion(Jugador anfitrion) {
        this.anfitrion = anfitrion;
    }
}
