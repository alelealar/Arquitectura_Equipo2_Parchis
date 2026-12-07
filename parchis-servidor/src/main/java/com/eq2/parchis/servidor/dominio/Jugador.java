package com.eq2.parchis.servidor.dominio;

import com.eq2.parchis.comunes.enums.ColorJugador;


import java.util.ArrayList;
import java.util.List;

/**
 * Representa a un Jugador dentro de la partida de parchis.
 */
public class Jugador {

    /**
     * Identificador unico del jugador
     */
    private Long idJugador;

    /**
     * Nombre del jugador dentro de la partida
     */
    private String nombre;

    /**
     * Color que representara al jugador dentro de la partida
     */
    private ColorJugador color;

    /**
     * Avatar que el jugador seleccione para representarlo
     */
    private String avatar;

    /**
     * Las fichas que le corresponden al jugador para jugar la partida
     */
    private List<Ficha> fichas = new ArrayList<>();
    /**
     * Color personalizado que se mostrará en la interfaz
     * gráfica para representar al jugador.
     */
    private ColorJugador colorPersonalizado;
    /**
     * Constructor default
     */
    public Jugador() {}

    /**
     * Constructor completo para inicializar un Jugador, con su ID, nombre, color y avatar.
     * @param idJugador Identificador unico del jugador
     * @param nombre Nombre del jugador
     * @param color Color que representara al jugador en la partida
     * @param avatar Avatar que representara al jugador en la partida
     */
    public Jugador(Long idJugador, String nombre, ColorJugador color, String avatar) {
        this.idJugador = idJugador;
        this.nombre = nombre;
        this.color = color;
        this.colorPersonalizado = color;
        this.avatar = avatar;
    }

    /**
     * Metodo para obtener el identificador unico del jugador
     * @return el ID del jugador
     */
    public Long getIdJugador() {
        return idJugador;
    }

    /**
     * Metodo para asignarle un ID a un jugador
     * @param idJugador el ID que se le asignara al jugador
     */
    public void setIdJugador(Long idJugador) {
        this.idJugador = idJugador;
    }

    /**
     * Metodo para obtener el nombre del jugador
     * @return el nombre del Jugador
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Metodo para asignarle el nombre a un jugador
     * @param nombre que se le asignara al jugador
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Metodo para obtener el color que representa
     * la base y las fichas del jugador
     * @return el color que represente al jugador
     */
    public ColorJugador getColor() {
        return color;
    }

    /**
     * Metodo para asignarle el color que representara a un jugador
     * @param color que se le asignara al jugador
     */
    public void setColor(ColorJugador color) {
        this.color = color;
    }

    /**
     * Metodo para obtener el avatar del jugador
     * @return el avatar que represente al jugador
     */
    public String getAvatar() {
        return avatar;
    }

    /**
     * Metodo para asignarle el avatar a un jugador
     * @param avatar que se le desea asignar al jugador
     */
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    /**
     * Metodo para obtener las fichas del jugador
     * @return una lista con las fichas correspondientes al jugador
     */
    public List<Ficha> getFichas() {
        return fichas;
    }

    /**
     * Obtiene el color personalizado del jugador.
     *
     * @return Color que se mostrará en la interfaz.
     */
    public ColorJugador getColorPersonalizado() {return colorPersonalizado != null ? colorPersonalizado : color;}

    /**
     * Asigna el color personalizado del jugador.
     *
     * @param colorPersonalizado Color seleccionado.
     */
    public void setColorPersonalizado(ColorJugador colorPersonalizado) {
        this.colorPersonalizado = colorPersonalizado;
    }

    /**
     * Crea las fichas que pertenecen al jugador.
     *
     * @param cantidad cantidad de fichas que tendrá el jugador.
     */
    public void crearFichas(int cantidad) {
        if (cantidad < 1 || cantidad > 6) {
            throw new IllegalArgumentException("La cantidad de fichas debe estar entre 1 y 6");
        }
        if (idJugador == null) {
            throw new IllegalStateException("El jugador debe tener un identificador");
        }
        fichas = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            Long idFicha = (idJugador * 10) + i + 1;
            Ficha ficha = new Ficha(idFicha, this);
            fichas.add(ficha);
        }
    }

    /**
     * Asigna las fichas correspondientes al jugador.
     *
     * @param fichas lista de fichas del jugador.
     */
    public void setFichas(List<Ficha> fichas) {
        this.fichas = fichas != null ? new ArrayList<>(fichas) : new ArrayList<>();
        for (Ficha ficha : this.fichas) {
            ficha.setJugador(this);
        }
    }
}
