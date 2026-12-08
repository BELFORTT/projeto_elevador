package br.edu.ifpb.elevador.app;

import java.util.logging.Logger;

public class Main {

    private static final Logger LOGGER =
            Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {

        LOGGER.info("==================================");
        LOGGER.info(" CENTRAL DE COMANDO DE ELEVADOR");
        LOGGER.info("==================================");
        LOGGER.info("Sistema iniciado com sucesso!");
    }
}
