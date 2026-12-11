package br.edu.ifpb.elevador.app;

import br.edu.ifpb.elevador.exception.EscalonadorException;
import br.edu.ifpb.elevador.factory.EscalonadorFactory;
import br.edu.ifpb.elevador.io.ConfiguracaoCenario;
import br.edu.ifpb.elevador.io.LeitorCSV;
import br.edu.ifpb.elevador.mediator.CentralDeComunicacao;
import br.edu.ifpb.elevador.mediator.MediadorPaineis;
import br.edu.ifpb.elevador.mediator.PainelCabine;
import br.edu.ifpb.elevador.mediator.PainelPavimento;
import br.edu.ifpb.elevador.mediator.PainelSupervisao;
import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.observer.EventoElevador;
import br.edu.ifpb.elevador.observer.PainelMonitoramento;
import br.edu.ifpb.elevador.service.CentralDeComando;
import br.edu.ifpb.elevador.service.MotorDeMovimentacao;

import java.util.List;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) {
        LeitorCSV leitor = new LeitorCSV();
        EscalonadorFactory factory = new EscalonadorFactory();

        try {
            ConfiguracaoCenario config = leitor.lerConfiguracao();
            List<Requisicao> requisicoes = leitor.lerRequisicoes();

            executarCenarioPrincipal(config, requisicoes, factory);
            compararAlgoritmos(config, requisicoes, factory);
            demonstrarOperacaoPartindoDoTerreo(config.getQuantidadePavimentos(), factory);
        } catch (EscalonadorException | IllegalArgumentException | IllegalStateException e) {
            System.err.println("Erro na simulação: " + e.getMessage());
        }
    }

    private static void executarCenarioPrincipal(
            ConfiguracaoCenario config,
            List<Requisicao> requisicoes,
            EscalonadorFactory factory) {
        Elevador elevador = new Elevador(config.getQuantidadePavimentos(), config.getAndarInicial());
        MediadorPaineis mediador = new CentralDeComunicacao(new CentralDeComando(elevador));
        PainelCabine cabine = new PainelCabine(mediador);
        PainelPavimento pavimento = new PainelPavimento(mediador);
        PainelSupervisao supervisao = new PainelSupervisao(mediador);
        PainelMonitoramento monitoramento = new PainelMonitoramento();

        mediador.registrarSupervisao(supervisao);
        mediador.adicionarObservador(monitoramento);

        registrarViaPaineis(requisicoes, cabine, pavimento);

        MotorDeMovimentacao motor = new MotorDeMovimentacao(elevador, factory.criarEscalonador(config.getAlgoritmo()));

        System.out.printf("Simulação CSV | Pavimentos: 0 a %d | Início: %d | Algoritmo: %s%n",
                elevador.getAndarMaximo(), elevador.getAndarAtual(), config.getAlgoritmo());
        imprimirQuadro(elevador.getEstado().getDescricao(), elevador.getAndarAtual(),
                elevador.isPortaAberta(), elevador.getRequisicoesPendentes(), "Estado inicial");

        motor.executarSimulacao();

        for (EventoElevador evento : monitoramento.getEventos()) {
            String rotulo = evento.estado().equals("Parado") ? "Atual" : evento.estado();
            imprimirQuadro(rotulo, evento.andar(), evento.portaAberta(), evento.fila(), evento.detalhe());
        }

        System.out.printf("Paradas: %s | Percurso: %s | Distância: %d andares%n",
                motor.getParadas(), motor.getPercurso(), motor.getDistanciaPercorrida());
        System.out.printf("Supervisão -> andar %d | %s | porta %s | pendentes: %d%n",
                supervisao.consultarAndarAtual(),
                supervisao.consultarEstado(),
                supervisao.isPortaAberta() ? "aberta" : "fechada",
                supervisao.consultarRequisicoesPendentes().size());
        System.out.println("Comandos registrados na supervisão:");
        for (String aviso : supervisao.consultarAvisos()) {
            System.out.println("  - " + aviso);
        }
    }

    private static void compararAlgoritmos(
            ConfiguracaoCenario config,
            List<Requisicao> requisicoes,
            EscalonadorFactory factory) {
        String[] algoritmos = {"FCFS", "SSTF", "SCAN", "HIBRIDO"};
        System.out.println();
        System.out.println("Comparativo (mesmo CSV):");

        for (String nome : algoritmos) {
            Elevador elevador = new Elevador(config.getQuantidadePavimentos(), config.getAndarInicial());
            for (Requisicao req : requisicoes) {
                elevador.adicionarRequisicao(new Requisicao(
                        req.getAndar(), req.getDirecaoDesejada(), req.isOrigemInterna(), req.getOrdemChegada()));
            }
            MotorDeMovimentacao motor = new MotorDeMovimentacao(elevador, factory.criarEscalonador(nome));
            motor.executarSimulacao();
            System.out.printf("  %-7s -> paradas: %-14s | distância: %d%n",
                    nome, motor.getParadas(), motor.getDistanciaPercorrida());
        }
    }

    private static void demonstrarOperacaoPartindoDoTerreo(int pavimentos, EscalonadorFactory factory) {
        System.out.println();
        System.out.println("Operação a partir do térreo, troca em execução e validações:");

        Elevador elevador = new Elevador(pavimentos);
        MediadorPaineis mediador = new CentralDeComunicacao(new CentralDeComando(elevador));
        PainelCabine cabine = new PainelCabine(mediador);
        PainelPavimento pavimento = new PainelPavimento(mediador);
        PainelSupervisao supervisao = new PainelSupervisao(mediador);
        mediador.registrarSupervisao(supervisao);

        System.out.printf("  Inicial: andar %d | %s | porta %s%n",
                supervisao.consultarAndarAtual(),
                supervisao.consultarEstado(),
                supervisao.isPortaAberta() ? "aberta" : "fechada");

        cabine.pressionarFecharPorta();
        cabine.pressionarAbrirPorta();
        supervisao.registrarDestinoInterno(4);
        supervisao.registrarChamadaExterna(2, Direcao.SUBINDO);

        MotorDeMovimentacao motor = new MotorDeMovimentacao(elevador, factory.criarEscalonador("FCFS"));
        motor.executarSimulacao();
        System.out.printf("  Ciclo 1 (FCFS) -> paradas: %s | andar final: %d%n",
                motor.getParadas(), supervisao.consultarAndarAtual());

        motor.setEscalonador(factory.criarEscalonador("SSTF"));
        pavimento.pressionarDescer(6);
        cabine.selecionarAndar(1);
        motor.executarSimulacao();
        System.out.printf("  Ciclo 2 (SSTF) -> paradas: %s | andar final: %d%n",
                motor.getParadas(), supervisao.consultarAndarAtual());

        testarRegra("Chamar DESCENDO no térreo", () -> pavimento.pressionarDescer(0));
        testarRegra("Solicitar andar inexistente", () -> cabine.selecionarAndar(pavimentos + 2));
        testarRegra("Algoritmo desconhecido", () -> factory.criarEscalonador("ALEATORIO"));
        testarRegra("Abrir porta subindo", () -> {
            Elevador emMovimento = new Elevador(pavimentos);
            MediadorPaineis canal = new CentralDeComunicacao(new CentralDeComando(emMovimento));
            PainelCabine painel = new PainelCabine(canal);
            emMovimento.iniciarSubida();
            painel.pressionarAbrirPorta();
        });
    }

    private static void registrarViaPaineis(
            List<Requisicao> requisicoes,
            PainelCabine cabine,
            PainelPavimento pavimento) {
        for (Requisicao req : requisicoes) {
            if (req.isOrigemInterna()) {
                cabine.selecionarAndar(req.getAndar());
            } else if (req.getDirecaoDesejada() == Direcao.SUBINDO) {
                pavimento.pressionarSubir(req.getAndar());
            } else {
                pavimento.pressionarDescer(req.getAndar());
            }
        }
    }

    private static void testarRegra(String descricao, Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            System.out.printf("  [bloqueado] %s: %s%n", descricao, e.getMessage());
        }
    }

    private static void imprimirQuadro(
            String status,
            int andar,
            boolean portaAberta,
            List<Requisicao> fila,
            String detalhe) {
        String pendentes = fila.isEmpty()
                ? "-"
                : fila.stream().map(Requisicao::etiqueta).collect(Collectors.joining(" "));
        String linhaFila = "| Fila: " + pendentes;
        String linhaStatus = String.format("| %-8s [ %d ] | Porta: %-7s",
                status, andar, portaAberta ? "aberta" : "fechada");
        int largura = Math.max(linhaFila.length(), linhaStatus.length()) + 1;
        String borda = "+" + "-".repeat(largura - 1) + "+";

        System.out.println(borda);
        System.out.printf("%-" + largura + "s|%n", linhaFila);
        System.out.println(borda);
        System.out.printf("%-" + largura + "s| %s%n", linhaStatus, detalhe);
        System.out.println(borda);
    }
}
