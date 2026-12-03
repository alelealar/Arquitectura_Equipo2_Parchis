package com.eq2.parchis.cliente.modelo;

import com.eq2.parchis.comunes.dtos.*;
import com.eq2.parchis.comunes.enums.TipoActualizacionModelo;
import com.eq2.parchis.comunes.eventos.*;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Almacena el estado local del cliente y notifica
 * a los observadores cuando recibe actualizaciones.
 */
public class ModeloCliente implements IModeloCliente {

    private final List<IObservador> observadores = new CopyOnWriteArrayList<>();
    private final Long idPartida;
    private final Long idJugadorLocal;
    private Long idJugadorActual;
    private Long idJugadorUltimoLanzamiento;
    private int resultadoDado;
    private List<FichaDTO> fichasMovibles;
    private PenalizacionDTO ultimaPenalizacion;
    private String ultimoError;

    public ModeloCliente(Long idPartida, Long idJugadorLocal, Long idJugadorActual) {
        this.idPartida = Objects.requireNonNull(idPartida);
        this.idJugadorLocal = Objects.requireNonNull(idJugadorLocal);
        this.idJugadorActual = idJugadorActual;
        this.resultadoDado = 0;
        this.fichasMovibles = List.of();
        this.ultimaPenalizacion = null;
        this.ultimoError = null;
    }

    @Override
    public void agregarObserver(IObservador observer) {
        if (observer != null && !observadores.contains(observer)) {
            observadores.add(observer);
        }
    }

    @Override
    public void eliminarObserver(IObservador observer) {
        observadores.remove(observer);
    }

    private void notificarObservers(TipoActualizacionModelo tipoActualizacionModelo) {
        for (IObservador observer : observadores) {
            observer.actualizar(tipoActualizacionModelo);
        }
    }

    @Override
    public void actualizarDado(DadoLanzadoDTO dto) {
        if (!Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        resultadoDado = dto.getResultadoDado();
        idJugadorUltimoLanzamiento = dto.getIdJugador();
        fichasMovibles = List.copyOf(dto.getFichasMovibles());
        ultimaPenalizacion = null;
        ultimoError = null;
        notificarObservers(TipoActualizacionModelo.DADO_LANZADO);
    }

    @Override
    public void actualizarTurno(TurnoCambiadoDTO dto) {
        if (!Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        idJugadorActual = dto.getIdJugadorActual();
        fichasMovibles = List.of();
        ultimoError = null;
        notificarObservers(TipoActualizacionModelo.TURNO_CAMBIADO);
    }

    @Override
    public void aplicarPenalizacion(PenalizacionDTO dto) {
        if (!Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        ultimaPenalizacion = dto;
        fichasMovibles = List.of();
        notificarObservers(TipoActualizacionModelo.PENALIZACION);
    }

    @Override
    public void registrarRechazo(LanzamientoRechazadoDTO dto) {
        if (dto.getIdPartida() != null && !Objects.equals(idPartida, dto.getIdPartida())) {
            return;
        }
        ultimoError = dto.getMotivo();
        notificarObservers(TipoActualizacionModelo.LANZAMIENTO_RECHAZADO);
    }

    @Override
    public boolean esMiTurno() {
        return Objects.equals(
                idJugadorLocal,
                idJugadorActual
        );
    }

    @Override
    public boolean puedeLanzarDado() {
        return esMiTurno() && fichasMovibles.isEmpty() && ultimaPenalizacion == null;
    }

    @Override
    public Long getIdPartida() {return idPartida;}

    @Override
    public Long getIdJugadorLocal() {return idJugadorLocal;}

    @Override
    public Long getIdJugadorActual() {return idJugadorActual;}

    @Override
    public Long getIdJugadorUltimoLanzamiento() {return idJugadorUltimoLanzamiento;}

    @Override
    public int getResultadoDado() {return resultadoDado;}

    @Override
    public List<FichaDTO> getFichasMovibles() {return fichasMovibles;}

    @Override
    public PenalizacionDTO getUltimaPenalizacion() {return ultimaPenalizacion;}

    @Override
    public String getUltimoError() {return ultimoError;}
}