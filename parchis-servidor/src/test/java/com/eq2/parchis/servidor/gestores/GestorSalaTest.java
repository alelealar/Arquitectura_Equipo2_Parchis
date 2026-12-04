package com.eq2.parchis.servidor.gestores;

import com.eq2.parchis.comunes.enums.ColorJugador;
import com.eq2.parchis.servidor.dominio.Partida;
import com.eq2.parchis.servidor.resultadosOperaciones.ResultadoConexion;
import com.eq2.parchis.servidor.resultadosOperaciones.TipoResultado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** H3a: camino principal de la sala. */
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
}
