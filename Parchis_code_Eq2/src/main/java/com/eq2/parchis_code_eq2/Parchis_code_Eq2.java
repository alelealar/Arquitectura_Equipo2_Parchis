package com.eq2.parchis_code_eq2;

import Vista.ConectarPartidaEnConsola;
import Vista.JuegoEnConsola;

import java.util.Scanner;

/**
 *
 * @author Home
 */
public class Parchis_code_Eq2 {

    public static void main(String[] args) {

        System.out.println("=======================================");
        System.out.println("                PARCHÍS                ");
        System.out.println("=======================================");
        System.out.println("1. Conectarse a partida (CU)");
        System.out.println("2. Jugar partida en consola");
        System.out.print("Opción: ");

        Scanner entrada = new Scanner(System.in);
        String opcion = entrada.hasNextLine() ? entrada.nextLine().trim() : "";

        switch (opcion) {
            case "1":
                new ConectarPartidaEnConsola(entrada).iniciar();
                break;
            case "2":
                new JuegoEnConsola().iniciar();
                break;
            default:
                System.out.println("Opción no válida.");
        }

    }
}
