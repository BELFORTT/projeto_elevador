
package br.edu.ifpb.elevador.app;

import br.edu.ifpb.elevador.factory.EscalonadorFactory;
import br.edu.ifpb.elevador.io.ConfiguracaoCenario;
import br.edu.ifpb.elevador.io.LeitorCSV;
import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.service.MotorDeMovimentacao;
import br.edu.ifpb.elevador.strategy.Escalonador;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        LeitorCSV leitor = new LeitorCSV();

        ConfiguracaoCenario configuracao = leitor.lerConfiguracao();
        List<Requisicao> requisicoes = leitor.lerRequisicoes();

        Elevador elevador = new Elevador(
                configuracao.getQuantidadePavimentos(),
                configuracao.getAndarInicial()
        );

        for (Requisicao requisicao : requisicoes) {
            elevador.adicionarRequisicao(requisicao);
        }

        EscalonadorFactory factory = new EscalonadorFactory();

        Escalonador escalonador = factory.criarEscalonador(
                configuracao.getAlgoritmo()
        );

        MotorDeMovimentacao motor = new MotorDeMovimentacao(
                elevador,
                escalonador
        );

        List<Integer> percurso = motor.executarSimulacao();

        int distanciaTotal = 0;

        for (int i = 1; i < percurso.size(); i++) {
            distanciaTotal += Math.abs(
                    percurso.get(i) - percurso.get(i - 1)
            );
        }

        System.out.println();
        System.out.println("========================================");
        System.out.println("       CENTRAL DE COMANDO - ELEVADOR");
        System.out.println("========================================");
        System.out.printf("Algoritmo utilizado: %s%n",
                configuracao.getAlgoritmo());
        System.out.printf("Andar inicial: %d%n",
                configuracao.getAndarInicial());
        System.out.printf("Percurso completo: %s%n", percurso);
        System.out.printf("Distância percorrida: %d andares%n",
                distanciaTotal);
        System.out.printf("Andar final: %d%n",
                elevador.getAndarAtual());
        System.out.printf("Estado final: %s%n",
                elevador.getEstado().getDescricao());
        System.out.printf("Porta aberta: %s%n",
                elevador.getPorta().isAberta() ? "Sim" : "Não");
        System.out.printf("Requisições pendentes: %d%n",
                elevador.getRequisicoesPendentes().size());
        System.out.println("========================================");
    }
}
