
package br.edu.ifpb.elevador.app;

import br.edu.ifpb.elevador.io.ConfiguracaoCenario;
import br.edu.ifpb.elevador.io.LeitorCSV;

import java.util.logging.Logger;

public class Main {

    private static final Logger LOGGER =
            Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {

        LeitorCSV leitor = new LeitorCSV();

        ConfiguracaoCenario configuracao = leitor.lerConfiguracao();

        LOGGER.info("Configuração carregada com sucesso!");
        LOGGER.info("Quantidade de pavimentos: "
                + configuracao.getQuantidadePavimentos());
        LOGGER.info("Andar inicial: "
                + configuracao.getAndarInicial());
        LOGGER.info("Algoritmo: "
                + configuracao.getAlgoritmo());
    }
}
