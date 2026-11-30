package com.parchis.comunes.red;

import com.parchis.comunes.dto.ConfiguracionDTO;
import com.parchis.comunes.eventos.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Convierte eventos a texto y texto a eventos para enviarlos por TCP. */
public class CodecEventos {
    private CodecEventos() {
    }

    private static String codificar(String texto) {
        // Base64 permite enviar nombres con acentos o separadores sin romper el mensaje.
        return Base64.getEncoder().encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }

    private static String decodificar(String texto) {
        return new String(Base64.getDecoder().decode(texto), StandardCharsets.UTF_8);
    }

    private static String escribirConfiguracion(ConfiguracionDTO config) {
        return codificar(config.getNombreSala()) + "|" + config.getCantidadFichas()
                + "|" + config.getCasillasSeguras() + "|" + config.getNumDadoSalida();
    }

    public static String serializar(EventoBase evento) {
        String datos;
        if (evento instanceof ConfigurarPartidaEvent) {
            ConfigurarPartidaEvent solicitud = (ConfigurarPartidaEvent) evento;
            datos = "CONFIGURAR|" + escribirConfiguracion(solicitud.getConfiguracion());
        } else if (evento instanceof PartidaConfiguradaEvent) {
            PartidaConfiguradaEvent respuesta = (PartidaConfiguradaEvent) evento;
            datos = "CONFIGURADA|" + codificar(respuesta.getIdPartida())
                    + "|" + codificar(respuesta.getInfoConexion())
                    + "|" + escribirConfiguracion(respuesta.getConfiguracion());
        } else if (evento instanceof EliminarPartidaEvent) {
            EliminarPartidaEvent solicitud = (EliminarPartidaEvent) evento;
            datos = "ELIMINAR|" + codificar(solicitud.getIdPartida());
        } else if (evento instanceof PartidaEliminadaEvent) {
            PartidaEliminadaEvent respuesta = (PartidaEliminadaEvent) evento;
            datos = "ELIMINADA|" + codificar(respuesta.getIdPartida());
        } else if (evento instanceof ErrorConfiguracionEvent) {
            ErrorConfiguracionEvent error = (ErrorConfiguracionEvent) evento;
            datos = "ERROR|" + codificar(error.getMensajeError());
        } else {
            throw new IllegalArgumentException("Evento desconocido.");
        }
        return "P1|" + codificar(evento.getIdEvento()) + "|" + evento.getTimestamp() + "|" + datos;
    }

    private static ConfiguracionDTO leerConfiguracion(String[] partes, int posicion) {
        String nombre = decodificar(partes[posicion]);
        int fichas = Integer.parseInt(partes[posicion + 1]);
        int seguras = Integer.parseInt(partes[posicion + 2]);
        int dado = Integer.parseInt(partes[posicion + 3]);
        return new ConfiguracionDTO(nombre, fichas, seguras, dado);
    }

    public static EventoBase deserializar(String trama) {
        try {
            String[] partes = trama.split("\\|", -1);
            if (partes.length < 5 || !partes[0].equals("P1")) {
                throw new IllegalArgumentException("Formato incorrecto.");
            }
            String id = decodificar(partes[1]);
            long fecha = Long.parseLong(partes[2]);
            String tipo = partes[3];

            if (tipo.equals("CONFIGURAR") && partes.length == 8) {
                return new ConfigurarPartidaEvent(id, fecha, leerConfiguracion(partes, 4));
            }
            if (tipo.equals("CONFIGURADA") && partes.length == 10) {
                return new PartidaConfiguradaEvent(id, fecha, decodificar(partes[4]),
                        decodificar(partes[5]), leerConfiguracion(partes, 6));
            }
            if (tipo.equals("ELIMINAR") && partes.length == 5) {
                return new EliminarPartidaEvent(id, fecha, decodificar(partes[4]));
            }
            if (tipo.equals("ELIMINADA") && partes.length == 5) {
                return new PartidaEliminadaEvent(id, fecha, decodificar(partes[4]));
            }
            if (tipo.equals("ERROR") && partes.length == 5) {
                return new ErrorConfiguracionEvent(id, fecha, decodificar(partes[4]));
            }
            throw new IllegalArgumentException("Evento desconocido.");
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("El mensaje recibido no es válido.", ex);
        }
    }
}
