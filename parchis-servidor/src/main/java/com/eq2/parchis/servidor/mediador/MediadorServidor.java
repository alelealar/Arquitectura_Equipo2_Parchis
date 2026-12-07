package com.eq2.parchis.servidor.mediador;

import com.eq2.parchis.comunes.dtos.*;

import com.eq2.parchis.servidor.dominio.Ficha;
import com.eq2.parchis.servidor.dominio.Jugador;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.dominio.Turno;

import com.eq2.parchis.servidor.gestores.*;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoConexion;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoInicio;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoLanzamiento;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoMovimiento;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoIncorporacion;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Mediador que coordina las operaciones
 * de los gestores del servidor.
 */
public class MediadorServidor implements IMediadorServidor {

    private final IGestorTurno gestorTurno;
    private final IGestorDado gestorDado;
    private IGestorConfigurarUsuario gestorConfiguracionUsuario;

    private final Map<Long, Partida> partidas;

    // Es null en el arranque de prueba sin sala (ServidorPruebaDado).
    private IGestorSala gestorSala;

    // Se asignan con el constructor completo.
    private IGestorFichas gestorFichas;
    private IGestorTablero gestorTablero;

    // Constructor para el servidor de pruebas.
    public MediadorServidor(IGestorTurno gestorTurno, IGestorDado gestorDado, Map<Long, Partida> partidas) {
        this.gestorTurno = Objects.requireNonNull(gestorTurno);
        this.gestorDado = Objects.requireNonNull(gestorDado);
        this.partidas = Objects.requireNonNull(partidas);
    }

    // Constructor para el servidor que abre una sala.
    public MediadorServidor(IGestorTurno gestorTurno, IGestorDado gestorDado,
                            IGestorSala gestorSala,
                            Map<Long, Partida> partidas) {
        this(gestorTurno, gestorDado, partidas);
        this.gestorSala = Objects.requireNonNull(gestorSala);
    }

    // Constructor completo.
    public MediadorServidor(IGestorTurno gestorTurno, IGestorDado gestorDado, IGestorFichas gestorFichas,
                            IGestorTablero gestorTablero, IGestorConfigurarUsuario gestorConfiguracionUsuario,
                            IGestorSala gestorSala,
                            Map<Long, Partida> partidas) {
        this(gestorTurno, gestorDado, partidas);
        this.gestorFichas = Objects.requireNonNull(gestorFichas);
        this.gestorTablero = Objects.requireNonNull(gestorTablero);
        this.gestorConfiguracionUsuario = Objects.requireNonNull(gestorConfiguracionUsuario);
        this.gestorSala = gestorSala;
    }

    // Delega en la sala.
    @Override
    public ResultadoConexion conectarJugador(long idConexion, String nombre) {
        return sala().conectarJugador(idConexion, nombre);
    }

    // Delega en la sala.
    @Override
    public ResultadoConexion responderSolicitud(long idConexionAnfitrion, long idSolicitud, boolean aceptada) {
        return sala().responderSolicitud(idConexionAnfitrion, idSolicitud, aceptada);
    }

    @Override
    public List<Long> configurarPartida(long idConexionAnfitrion, long idPartida,
                                        ConfiguracionPartidaDTO configuracion) {
        return sala().configurarPartida(idConexionAnfitrion, idPartida, configuracion);
    }

    @Override
    public UsuarioConfiguradoDTO configurarUsuario(SolicitudConfigurarUsuarioDTO solicitud, Long idJugador) {
        if (solicitud == null || solicitud.getIdPartida() == null) {
            throw new IllegalArgumentException("La solicitud de configuración es inválida.");
        }
        if (idJugador == null) {
            throw new IllegalArgumentException("El jugador no está registrado.");
        }
        Partida partida = partidas.get(solicitud.getIdPartida());
        if (partida == null) {
            throw new IllegalStateException("La partida no existe.");
        }
        if (gestorConfiguracionUsuario == null) {
            throw new IllegalStateException("El gestor de configuración no está disponible.");
        }
        synchronized (sala()) {
            Jugador jugador = partida.getJugadores()
                    .stream()
                    .filter(j -> Objects.equals(
                            j.getIdJugador(),
                            idJugador
                    ))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("El jugador no pertenece a la partida."));

            return gestorConfiguracionUsuario.configurarUsuario(
                    partida,
                    jugador,
                    solicitud
            );
        }
    }

    // Delega en la sala.
    @Override
    public ResultadoInicio iniciarPartida(long idConexionAnfitrion) {
        return sala().iniciarPartida(idConexionAnfitrion);
    }

    @Override
    public ResultadoInicio consumirInicioAutomatico() {
        if (gestorSala instanceof GestorSala salaConcreta) {
            return salaConcreta.consumirInicioAutomatico();
        }
        return null;
    }

    @Override
    public ResultadoLanzamiento lanzarDado(SolicitudLanzarDadoDTO solicitud, Long idJugador) {
        if (solicitud == null || solicitud.getIdPartida() == null) {
            throw new IllegalArgumentException("La solicitud de lanzamiento es inválida.");
        }
        Partida partida = partidas.get(solicitud.getIdPartida());
        if (partida == null) {
            throw new IllegalStateException("La partida no existe.");
        }
        synchronized (partida) {
            // 1. Validar que el jugador pueda lanzar.
            gestorTurno.validarLanzamiento(partida, idJugador);

            // 2. Guardar el estado anterior al lanzamiento.
            Long idJugadorAnterior = gestorTurno.obtenerIdJugadorActual(partida);
            Turno turnoAnterior = partida.getTurnoActual();
            int lanzamientosAnteriores = turnoAnterior.getLanzamientosRealizados();
            Ficha ultimaFichaMovida = turnoAnterior.getUltimaFichaMovida();

            // 3. Ejecutar el lanzamiento.
            DadoLanzadoDTO dadoLanzado = gestorDado.lanzarDado(partida);

            // 4. Detectar penalización.
            PenalizacionDTO penalizacion = null;
            if (dadoLanzado.getResultadoDado() == 6 && lanzamientosAnteriores + 1 >= Turno.MAX_LANZAMIENTOS) {
                FichaDTO fichaPenalizada = null;
                if (ultimaFichaMovida != null) {
                    fichaPenalizada = convertirFichaDTO(ultimaFichaMovida);
                }
                penalizacion = new PenalizacionDTO(
                        partida.getIdPartida(),
                        idJugadorAnterior,
                        fichaPenalizada,
                        "Penalización por tres seises consecutivos."
                );
            }

            // 5. Detectar cambio de turno.
            Long idJugadorActual = gestorTurno.obtenerIdJugadorActual(partida);
            TurnoCambiadoDTO turnoCambiado = null;
            if (!Objects.equals(idJugadorAnterior, idJugadorActual)) {
                turnoCambiado = new TurnoCambiadoDTO(
                        partida.getIdPartida(),
                        idJugadorAnterior,
                        idJugadorActual
                );
            }

            // 6. Devolver los resultados.
            return new ResultadoLanzamiento(
                    dadoLanzado,
                    penalizacion,
                    turnoCambiado
            );
        }
    }

    @Override
    public ResultadoMovimiento moverFicha(SolicitudMoverFichaDTO solicitud, Long idJugador) {
        if (solicitud == null || solicitud.getIdPartida() == null || solicitud.getIdFicha() == null) {
            throw new IllegalArgumentException("La solicitud de movimiento es inválida.");
        }
        Partida partida = partidas.get(solicitud.getIdPartida());
        if (partida == null) {
            throw new IllegalStateException("La partida no existe.");
        }
        synchronized (partida) {
            // Validar el turno y la ficha elegida.
            gestorTurno.validarMovimiento(partida, idJugador);
            fichas().validarMovimiento(partida, idJugador, solicitud.getIdFicha());

            // Guardar dónde estaba cada ficha.
            Map<Long, FichaDTO> antes = tablero().obtenerFichas(partida);

            // Mover la ficha.
            int valorUsado = fichas().moverFicha(partida, solicitud.getIdFicha());
            List<FichaDTO> cambios = tablero().compararCambios(antes, partida, solicitud.getIdFicha());

            Long idFichaCapturada = null;
            for (FichaDTO fichaCambio : cambios) {
                if (!Objects.equals(fichaCambio.getIdFicha(), solicitud.getIdFicha())
                        && !Objects.equals(fichaCambio.getIdJugador(), idJugador)
                        && fichaCambio.getEstado() == com.eq2.parchis.comunes.enums.EstadoFicha.EN_BASE) {
                    idFichaCapturada = fichaCambio.getIdFicha();
                    break;
                }
            }
            boolean huboCaptura = idFichaCapturada != null;
            boolean bonoPendiente = partida.isBonoCapturaPendiente() || partida.isBonoMetaPendiente();
            Integer valorBono = null;
            if (partida.isBonoCapturaPendiente() || partida.isBonoCapturaPerdido()) {
                valorBono = 20;
            } else if (partida.isBonoMetaPendiente() || partida.isBonoMetaPerdido()) {
                valorBono = 10;
            }
            boolean bonoPerdido = partida.isBonoCapturaPerdido() || partida.isBonoMetaPerdido();

            // 4. Reportar las fichas que cambiaron y las que aún se pueden mover.
            FichaMovidaDTO fichaMovida = new FichaMovidaDTO(
                    partida.getIdPartida(),
                    idJugador,
                    solicitud.getIdFicha(),
                    valorUsado,
                    cambios,
                    tablero().obtenerFichasMovibles(partida),
                    huboCaptura,
                    idFichaCapturada,
                    bonoPendiente,
                    valorBono,
                    bonoPerdido
            );

            // 5. Detectar cambio de turno.
            Long idJugadorActual = gestorTurno.obtenerIdJugadorActual(partida);
            TurnoCambiadoDTO turnoCambiado = null;
            if (!Objects.equals(idJugador, idJugadorActual)) {
                turnoCambiado = new TurnoCambiadoDTO(partida.getIdPartida(), idJugador, idJugadorActual);
            }

            // 6. Detectar si la partida finalizó tras el movimiento.
            PartidaFinalizadaDTO partidaFinalizada = null;
            if (partida.getEstadoPartida() == com.eq2.parchis.comunes.enums.EstadoPartida.FINALIZADA) {
                partida.calcularYGuardarEnMarcador();
                List<EntradaRankingDTO> ranking = partida.getMarcador().entrySet().stream()
                        .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                        .map(entry -> {
                            Jugador j = entry.getKey();
                            String colorStr = j.getColor() != null ? j.getColor().name() : "";
                            return new EntradaRankingDTO(j.getIdJugador(), j.getNombre(), colorStr, entry.getValue(), 0);
                        })
                        .toList();

                List<EntradaRankingDTO> rankingNumerado = new java.util.ArrayList<>();
                for (int i = 0; i < ranking.size(); i++) {
                    EntradaRankingDTO item = ranking.get(i);
                    rankingNumerado.add(new EntradaRankingDTO(
                            item.getIdJugador(), item.getNombre(), item.getColor(), item.getPuntaje(), i + 1));
                }

                EntradaRankingDTO ganador = rankingNumerado.isEmpty() ? null : rankingNumerado.get(0);
                Long idGanador = ganador != null ? ganador.getIdJugador() : idJugador;
                String nombreGanador = ganador != null ? ganador.getNombre() : "";

                partidaFinalizada = new PartidaFinalizadaDTO(
                        partida.getIdPartida(), idGanador, nombreGanador, rankingNumerado);
            }

            return new ResultadoMovimiento(fichaMovida, turnoCambiado, partidaFinalizada);
        }
    }

    @Override
    public ResultadoIncorporacion incorporarFicha(SolicitudIncorporarFichaDTO solicitud, Long idJugador) {
        if (solicitud == null) {
            throw new IllegalArgumentException("La solicitud es obligatoria.");
        }
        if (solicitud.getIdPartida() == null) {
            throw new IllegalArgumentException("El identificador de la partida es obligatorio.");
        }
        Partida partida = partidas.get(solicitud.getIdPartida());
        if (partida == null) {
            throw new IllegalStateException("La partida no existe.");
        }

        synchronized (partida) {
            Long idJugadorAnterior = gestorTurno.obtenerIdJugadorActual(partida);
            FichaIncorporadaDTO fichaIncorporada = gestorFichas.incorporarFicha(partida, idJugador, solicitud.getIdFicha());
            Long idJugadorActual = gestorTurno.obtenerIdJugadorActual(partida);
            TurnoCambiadoDTO turnoCambiado = null;
            if (!Objects.equals(idJugadorAnterior, idJugadorActual)) {
                turnoCambiado = new TurnoCambiadoDTO(partida.getIdPartida(), idJugadorAnterior, idJugadorActual);
            }
            return new ResultadoIncorporacion(fichaIncorporada, turnoCambiado);
        }
    }

    private IGestorFichas fichas() {
        if (gestorFichas == null) {
            throw new IllegalStateException("El servidor no tiene gestor de fichas configurado.");
        }
        return gestorFichas;
    }

    private IGestorTablero tablero() {
        if (gestorTablero == null) {
            throw new IllegalStateException("El servidor no tiene gestor de tablero configurado.");
        }
        return gestorTablero;
    }

    private IGestorSala sala() {
        if (gestorSala == null) {
            throw new IllegalStateException("El servidor no tiene sala configurada.");
        }
        return gestorSala;
    }

    private FichaDTO convertirFichaDTO(Ficha ficha) {
        Integer numeroCasilla = null;
        if (ficha.getCasillaActual() != null) {
            numeroCasilla = ficha.getCasillaActual().getNumeroCasilla();
        }
        return new FichaDTO(
                ficha.getIdFicha(),
                ficha.getJugador().getIdJugador(),
                ficha.getJugador().getColor(),
                ficha.getEstado(),
                ficha.getPasosDados(),
                numeroCasilla
        );
    }
}