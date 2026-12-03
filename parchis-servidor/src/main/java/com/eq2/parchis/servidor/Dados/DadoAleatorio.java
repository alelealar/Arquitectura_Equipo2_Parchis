package com.eq2.parchis.servidor.Dados;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Clase que implementa la interfaz IDado para utilizar el metodo de lanzar
 * Esta clase genera el numero del dado aleatoriamente entre el 1 al 6
 * */
public class DadoAleatorio implements IDado{

    @Override
    public int lanzar() {
        return ThreadLocalRandom.current().nextInt(1, 7);
    }
}
