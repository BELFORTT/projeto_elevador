
package br.edu.ifpb.elevador.app;

import br.edu.ifpb.elevador.factory.EscalonadorFactory;
import br.edu.ifpb.elevador.io.ConfiguracaoCenario;
import br.edu.ifpb.elevador.io.LeitorCSV;
import br.edu.ifpb.elevador.mediator.CentralDeComunicacao;
import br.edu.ifpb.elevador.mediator.PainelCabine;
import br.edu.ifpb.elevador.mediator.PainelPavimento;
import br.edu.ifpb.elevador.mediator.PainelSupervisao;
import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.service.CentralDeComando;
import br.edu.ifpb.elevador.service.MotorDeMovimentacao;
import br.edu.ifpb.elevador.strategy.Escalonador;
import br.edu.ifpb.elevador.observer.PainelMonitoramento;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        LeitorCSV leitor = new LeitorCSV();

        ConfiguracaoCenario configuracao = leitor.lerConfiguracao();
        List<Requisicao> requisicoes = leitor.lerRequisicoes();

        Elevador elevador = new Elevador(
                configuracao.getQuantidadePavimentos(),
                configuracao.getAndarInicial());

        for (Requisicao requisicao : requisicoes) {
            elevador.adicionarRequisicao(requisicao);
        }

        // Configuração do Mediator e dos painéis
        CentralDeComando centralDeComando = new CentralDeComando(elevador);
        CentralDeComunicacao centralDeComunicacao =
                new CentralDeComunicacao(centralDeComando);

        PainelCabine painelCabine =
                new PainelCabine(centralDeComunicacao);

        PainelPavimento painelPavimento =
                new PainelPavimento(centralDeComunicacao);

        PainelSupervisao painelSupervisao =
                new PainelSupervisao(centralDeComunicacao);

        // Cadastro do observador de monitoramento
        PainelMonitoramento painelMonitoramento = new PainelMonitoramento();
        centralDeComunicacao.adicionarObservador(painelMonitoramento);

        // Consultas iniciais do painel de supervisão
        System.out.println();
        System.out.println("========== PAINEL DE SUPERVISÃO ==========");
        System.out.printf("Andar atual: %d%n",
                painelSupervisao.consultarAndarAtual());
        System.out.printf("Estado: %s%n",
                painelSupervisao.consultarEstado());
        System.out.printf("Requisições pendentes: %d%n",
                painelSupervisao.consultarRequisicoesPendentes().size());
        System.out.println("==========================================");

        // Configuração do algoritmo
        EscalonadorFactory factory = new EscalonadorFactory();

        Escalonador escalonador = factory.criarEscalonador(
                configuracao.getAlgoritmo());

        MotorDeMovimentacao motor = new MotorDeMovimentacao(
                elevador,
                escalonador);

        List<Integer> percurso = motor.executarSimulacao();

        int distanciaTotal = 0;

        for (int i = 1; i < percurso.size(); i++) {
            distanciaTotal += Math.abs(
                    percurso.get(i) - percurso.get(i - 1));
        }

        // Consultas finais do painel de supervisão
        System.out.println();
        System.out.println("========== SUPERVISÃO FINAL =============");
        System.out.printf("Andar atual: %d%n",
                painelSupervisao.consultarAndarAtual());
        System.out.printf("Estado: %s%n",
                painelSupervisao.consultarEstado());
        System.out.printf("Requisições pendentes: %d%n",
                painelSupervisao.consultarRequisicoesPendentes().size());
        System.out.println("==========================================");

        // Resultado da simulação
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
                elevador.isPortaAberta() ? "Sim" : "Não");
        System.out.printf("Requisições pendentes: %d%n",
                elevador.getRequisicoesPendentes().size());
        System.out.println("========================================");

        // Demonstração da comunicação entre os painéis
        System.out.println();
        System.out.println("========== DEMONSTRAÇÃO DO MEDIATOR ==========");

        System.out.println("\n[PAINEL DA CABINE]");
        painelCabine.selecionarAndar(0);
        System.out.println("Destino interno registrado: andar 0.");

        System.out.println("\n[PAINEL DO PAVIMENTO]");
        painelPavimento.pressionarSubir(5);
        System.out.println("Chamada externa registrada: andar 5, subir.");

        System.out.println("\n[PAINEL DE SUPERVISÃO]");
        List<Requisicao> pendencias =
                painelSupervisao.consultarRequisicoesPendentes();

        System.out.println("Requisições pendentes:");

        for (Requisicao requisicao : pendencias) {
            System.out.printf(
                    "Andar: %d | Origem: %s | Direção: %s%n",
                    requisicao.getAndar(),
                    requisicao.isOrigemInterna() ? "Interna" : "Externa",
                    requisicao.getDirecaoDesejada());
        }

        System.out.println("===============================================");
    }
}
