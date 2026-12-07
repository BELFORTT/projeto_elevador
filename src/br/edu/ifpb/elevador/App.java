package br.edu.ifpb.elevador;

import br.edu.ifpb.elevador.command.BotoeiraCabina;
import br.edu.ifpb.elevador.command.ComandoChamarPavimento;
import br.edu.ifpb.elevador.core.CentralElevador;
import br.edu.ifpb.elevador.exception.OperacaoPortaException;
import br.edu.ifpb.elevador.memento.CofreOperacao;
import br.edu.ifpb.elevador.memento.RegistroEstado;
import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.observer.PainelCabina;
import br.edu.ifpb.elevador.strategy.EscalonamentoFcfs;
import br.edu.ifpb.elevador.strategy.EscalonamentoSstf;
import br.edu.ifpb.elevador.strategy.EstrategiaEscalonamento;

import java.io.PrintWriter;

public class App {

    public static void main(String[] args) {
        PrintWriter saida = new PrintWriter(System.out, true);

        saida.println("Simulacao parcial - Central de Comando de Elevador");
        saida.println("Cenario base do enunciado: 10 pavimentos (0 a 9), partindo do 5");
        saida.println("Chamadas: [8, 3^, 1, 7v]\n");

        rodarCenarioBase(new EscalonamentoFcfs(), saida);
        rodarCenarioBase(new EscalonamentoSstf(), saida);
        demonstrarPortaEmMovimentoEMemento(saida);
    }

    private static void rodarCenarioBase(EstrategiaEscalonamento estrategia, PrintWriter saida) {
        CentralElevador.reiniciar();
        CentralElevador central = CentralElevador.inicializar(10, estrategia);

        // inicia no terreo (requisito a) e vai ate o andar 5 para reproduzir o exemplo do PDF
        central.registrarChamadaInterna(5);
        central.executarTodasChamadas();
        central.zerarMetricasDeTrajeto();

        PainelCabina painel = new PainelCabina(quadro -> {
            saida.println(quadro);
            saida.println();
        });
        central.adicionarObservador(painel);

        saida.println("--- Estrategia: " + estrategia.getNome() + " ---");
        BotoeiraCabina cabina = new BotoeiraCabina(central);
        cabina.apertarAndar(8);
        cabina.disparar(new ComandoChamarPavimento(central, 3, Sentido.SUBINDO));
        cabina.apertarAndar(1);
        cabina.disparar(new ComandoChamarPavimento(central, 7, Sentido.DESCENDO));

        central.executarTodasChamadas();

        saida.println("Paradas atendidas: " + central.getParadasRealizadas());
        saida.println("Total percorrido: " + central.getPavimentosPercorridos() + " pavimentos");
        saida.println("Andar final: " + central.getPavimentoAtual()
                + " | Estado: " + central.getNomeEstado()
                + " | Porta aberta: " + central.isPortaAberta());
        saida.println();
    }

    private static void demonstrarPortaEmMovimentoEMemento(PrintWriter saida) {
        CentralElevador.reiniciar();
        CentralElevador central = CentralElevador.inicializar(10, new EscalonamentoFcfs());
        CofreOperacao cofre = new CofreOperacao();

        central.registrarChamadaInterna(4);
        central.registrarChamadaExterna(7, Sentido.DESCENDO);

        // anda um pavimento (0 -> 1) e tenta abrir a porta com a cabina andando
        central.processarProximoPasso();
        saida.println("--- Teste rapido de seguranca e Memento ---");
        try {
            central.abrirPorta();
        } catch (OperacaoPortaException e) {
            saida.println("Bloqueio esperado: " + e.getMessage());
        }

        // salva retrato antes de simular uma interrupcao / mudanca na fila
        cofre.guardar(central.criarRegistroEstado("Simulacao de queda de energia"));
        central.definirEstrategia(new EscalonamentoSstf());
        central.registrarChamadaInterna(9);
        saida.println("Antes de restaurar -> estrategia: " + central.getEstrategia().getNome()
                + " | fila: " + central.getChamadasPendentes());

        RegistroEstado salvo = cofre.retirarUltimo();
        central.restaurar(salvo);
        saida.println("Apos restaurar     -> estrategia: " + central.getEstrategia().getNome()
                + " | fila: " + central.getChamadasPendentes()
                + " | andar: " + central.getPavimentoAtual()
                + " | porta aberta: " + central.isPortaAberta());
    }
}
