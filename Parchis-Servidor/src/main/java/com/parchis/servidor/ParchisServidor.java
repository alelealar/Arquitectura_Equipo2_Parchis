package com.parchis.servidor;

import com.parchis.servidor.red.ServidorTCP;

public class ParchisServidor {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int puerto = 5000;

        try {
            if (args.length > 0) {
                host = args[0];
            }
            if (args.length > 1) {
                puerto = Integer.parseInt(args[1]);
            }
            final ServidorTCP servidor = new ServidorTCP(host, puerto);
            Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
                @Override
                public void run() {
                    servidor.close();
                }
            }));
            System.out.println("Servidor Parchís escuchando en " + host + ":" + servidor.getPuerto());
            servidor.atender();
        } catch (Exception ex) {
            System.err.println("No se pudo iniciar el servidor: " + ex.getMessage());
            System.exit(1);
        }
    }
}
