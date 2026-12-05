package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.dtos.PartidaIniciadaDTO;
import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.comunes.enums.EstadoFicha;
import com.eq2.parchis.comunes.enums.EstadoPartida;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoConexion;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoInicio;
import com.eq2.parchis.servidor.resultadosOperaciones.TipoResultado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Camino principal de la sala e inicio de la partida. */
class GestorSalaTest {

    private Partida partida;
    private GestorSala sala;

    @BeforeEach
    void preparar() {
        partida = new Partida(1L);
        sala = new GestorSala(partida);
    }

    @Test
    void elPrimeroEntraDirectoComoAnfitrion() {
        ResultadoConexion r = sala.conectarJugador(1, "Oliver");

        assertEquals(TipoResultado.ADMITIDO, r.getTipo());
        assertEquals("Oliver", partida.getAnfitrion().getNombre());
        assertEquals(r.getJugador(), r.getSala().getAnfitrion());
        assertEquals(1, r.getSala().getJugadores().size());
        assertTrue(r.getConexionesEnSala().isEmpty());
    }

    @Test
    void elSegundoQuedaPendienteDelAnfitrion() {
        sala.conectarJugador(1, "Oliver");

        ResultadoConexion r = sala.conectarJugador(2, "Vale");

        assertEquals(TipoResultado.PENDIENTE, r.getTipo());
        assertEquals(1L, r.getIdConexionAnfitrion());
        assertEquals("Vale", r.getSolicitud().getNombreJugador());
        assertEquals(1, partida.getJugadores().size(), "aún no entra a la partida");
    }

    @Test
    void alAceptarEntraYSeAvisaALosQueYaEstaban() {
        sala.conectarJugador(1, "Oliver");
        long idSolicitud = sala.conectarJugador(2, "Vale").getSolicitud().getIdSolicitud();

        ResultadoConexion r = sala.responderSolicitud(1, idSolicitud, true);

        assertEquals(TipoResultado.ADMITIDO, r.getTipo());
        assertEquals(2L, r.getIdConexionSolicitante());
        assertEquals(List.of(1L), r.getConexionesEnSala());
        assertEquals(2, r.getSala().getJugadores().size());
        assertEquals("Oliver", r.getSala().getAnfitrion().getNombre());
        assertEquals(2, partida.getJugadores().size());
    }

    @Test
    void asignaColoresDistintosEnOrdenDeLlegada() {
        sala.conectarJugador(1, "Oliver");
        long idSolicitud = sala.conectarJugador(2, "Vale").getSolicitud().getIdSolicitud();
        sala.responderSolicitud(1, idSolicitud, true);

        assertEquals(ColorJugador.ROJO, partida.getJugadores().get(0).getColor());
        assertEquals(ColorJugador.AZUL, partida.getJugadores().get(1).getColor());
    }

    @Test
    void soloElAnfitrionPuedeResponder() {
        sala.conectarJugador(1, "Oliver");
        long idSolicitud = sala.conectarJugador(2, "Vale").getSolicitud().getIdSolicitud();

        assertThrows(IllegalStateException.class, () -> sala.responderSolicitud(2, idSolicitud, true));
    }

    @Test
    void unaSolicitudSoloSeRespondeUnaVez() {
        sala.conectarJugador(1, "Oliver");
        long idSolicitud = sala.conectarJugador(2, "Vale").getSolicitud().getIdSolicitud();
        sala.responderSolicitud(1, idSolicitud, true);

        assertThrows(IllegalStateException.class, () -> sala.responderSolicitud(1, idSolicitud, true));
    }

    @Test
    void elNombreEsObligatorio() {
        assertThrows(IllegalArgumentException.class, () -> sala.conectarJugador(1, "  "));
    }

    @Test
    void elAnfitrionIniciaYCadaJugadorRecibeElArranque() {
        salaConDosJugadores();

        ResultadoInicio r = sala.iniciarPartida(1);

        PartidaIniciadaDTO dto = r.getPartida();
        assertEquals(EstadoPartida.EN_CURSO, partida.getEstadoPartida());
        assertEquals(1L, dto.getIdPartida());
        assertEquals(List.of("Oliver", "Vale"), dto.getJugadores().stream().map(j -> j.getNombre()).toList());
        assertEquals(dto.getJugadores().get(0).getIdJugador(), dto.getIdJugadorEnTurno());
        assertEquals(List.of(1L, 2L), r.getConexionesJugadores());
    }

    @Test
    void alIniciarSeEnvianLasFichasEnLaBase() {
        salaConDosJugadores();

        PartidaIniciadaDTO dto = sala.iniciarPartida(1).getPartida();

        assertEquals(8, dto.getFichas().size());
        assertTrue(dto.getFichas().stream().allMatch(f -> f.getEstado() == EstadoFicha.EN_BASE));
    }

    @Test
    void soloElAnfitrionPuedeIniciar() {
        salaConDosJugadores();

        assertThrows(IllegalStateException.class, () -> sala.iniciarPartida(2));
        assertEquals(EstadoPartida.EN_ESPERA, partida.getEstadoPartida());
    }

    @Test
    void noSeIniciaConUnSoloJugador() {
        sala.conectarJugador(1, "Oliver");

        assertThrows(IllegalStateException.class, () -> sala.iniciarPartida(1));
        assertEquals(EstadoPartida.EN_ESPERA, partida.getEstadoPartida());
    }

    @Test
    void trasIniciarSeDescartanSolicitudesYNoEntraNadie() {
        salaConDosJugadores();
        long pendiente = sala.conectarJugador(3, "Ana").getSolicitud().getIdSolicitud();

        sala.iniciarPartida(1);

        assertThrows(IllegalStateException.class, () -> sala.responderSolicitud(1, pendiente, true));
        assertThrows(IllegalStateException.class, () -> sala.conectarJugador(4, "Luis"));
        assertEquals(2, partida.getJugadores().size());
    }

    // Oliver (conexión 1) es el anfitrión y aceptó a Vale (conexión 2).
    private void salaConDosJugadores() {
        sala.conectarJugador(1, "Oliver");
        long idSolicitud = sala.conectarJugador(2, "Vale").getSolicitud().getIdSolicitud();
        sala.responderSolicitud(1, idSolicitud, true);
    }
}
