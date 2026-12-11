package br.edu.ifpb.elevador.service;

import br.edu.ifpb.elevador.exception.EscalonadorException;
import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.state.EstadoParado;
import br.edu.ifpb.elevador.strategy.Escalonador;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MotorDeMovimentacao {
    private final Elevador elevador;
    private final List<Integer> percurso = new ArrayList<>();
    private final List<Integer> paradas = new ArrayList<>();
    private Escalonador escalonador;
    private Direcao direcaoAtual = Direcao.NENHUMA;

    public MotorDeMovimentacao(Elevador elevador, Escalonador escalonador) {
        this.elevador = Objects.requireNonNull(elevador, "O elevador não pode ser nulo.");
        this.escalonador = Objects.requireNonNull(escalonador, "O escalonador não pode ser nulo.");
        this.percurso.add(elevador.getAndarAtual());
    }

    public void setEscalonador(Escalonador escalonador) {
        this.escalonador = Objects.requireNonNull(escalonador, "O escalonador não pode ser nulo.");
    }

    public List<Integer> executarSimulacao() {
        percurso.clear();
        paradas.clear();
        percurso.add(elevador.getAndarAtual());

        if (!(elevador.getEstado() instanceof EstadoParado)) {
            elevador.parar(false);
        }

        boolean jaInverteu = false;

        while (!elevador.getRequisicoesPendentes().isEmpty()) {
            Requisicao proxima = escalonador.selecionarProximaRequisicao(
                    elevador.getAndarAtual(),
                    direcaoAtual,
                    elevador.getAndarMinimo(),
                    elevador.getAndarMaximo(),
                    elevador.getRequisicoesPendentes()
            );

            if (proxima == null) {
                if (escalonador.percorreAteExtremo() && !jaInverteu) {
                    jaInverteu = true;
                    avancarAteExtremo();
                    inverterDirecao();
                    continue;
                }
                throw new EscalonadorException("O escalonador não selecionou nenhuma requisição pendente.");
            }

            jaInverteu = false;

            if (proxima.getAndar() == elevador.getAndarAtual()) {
                concluirAtendimento(proxima, false);
                continue;
            }

            moverUmAndarEmDirecao(proxima.getAndar());
            if (elevador.getAndarAtual() == proxima.getAndar()) {
                concluirAtendimento(proxima, true);
            }
        }

        direcaoAtual = Direcao.NENHUMA;
        elevador.parar(true);
        return List.copyOf(percurso);
    }

    private void moverUmAndarEmDirecao(int destino) {
        Direcao desejada = destino > elevador.getAndarAtual() ? Direcao.SUBINDO : Direcao.DESCENDO;
        boolean parado = elevador.getEstado() instanceof EstadoParado;

        if (!parado && direcaoAtual != desejada) {
            elevador.parar(false);
            parado = true;
        }
        if (parado) {
            direcaoAtual = desejada;
            if (desejada == Direcao.SUBINDO) {
                elevador.iniciarSubida();
            } else {
                elevador.iniciarDescida();
            }
        }

        elevador.mover();
        percurso.add(elevador.getAndarAtual());
    }

    private void concluirAtendimento(Requisicao alvo, boolean veioEmMovimento) {
        // Remove da fila antes de parar/notificar para o painel já refletir o destino atendido.
        elevador.atenderRequisicoes(alvo, direcaoAtual, escalonador.consideraDirecaoNaParada());
        elevador.envelhecerRequisicoes();
        paradas.add(elevador.getAndarAtual());

        if (veioEmMovimento || !elevador.isPortaAberta()) {
            elevador.parar(true);
        } else {
            elevador.notificar("Atendimento no andar atual");
        }
    }

    private void avancarAteExtremo() {
        if (direcaoAtual == Direcao.NENHUMA) {
            direcaoAtual = Direcao.SUBINDO;
        }
        int extremo = direcaoAtual == Direcao.SUBINDO
                ? elevador.getAndarMaximo()
                : elevador.getAndarMinimo();

        if (elevador.getAndarAtual() != extremo) {
            while (elevador.getAndarAtual() != extremo) {
                moverUmAndarEmDirecao(extremo);
            }
            elevador.parar(false);
        }
    }

    private void inverterDirecao() {
        direcaoAtual = direcaoAtual == Direcao.SUBINDO ? Direcao.DESCENDO : Direcao.SUBINDO;
    }

    public List<Integer> getPercurso() {
        return List.copyOf(percurso);
    }

    public List<Integer> getParadas() {
        return List.copyOf(paradas);
    }

    public int getDistanciaPercorrida() {
        int total = 0;
        for (int i = 1; i < percurso.size(); i++) {
            total += Math.abs(percurso.get(i) - percurso.get(i - 1));
        }
        return total;
    }
}
