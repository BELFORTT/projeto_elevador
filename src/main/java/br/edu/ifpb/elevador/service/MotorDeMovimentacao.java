package br.edu.ifpb.elevador.service;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.state.EstadoDescendo;
import br.edu.ifpb.elevador.state.EstadoParado;
import br.edu.ifpb.elevador.state.EstadoSubindo;
import br.edu.ifpb.elevador.strategy.Escalonador;
import br.edu.ifpb.elevador.strategy.SCANEscalonador;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MotorDeMovimentacao {

    private final Elevador elevador;
    private final Escalonador escalonador;
    private final List<Integer> percurso;

    private Direcao direcaoAtual;

    public MotorDeMovimentacao(Elevador elevador, Escalonador escalonador) {
        this.elevador = Objects.requireNonNull(
                elevador, "O elevador não pode ser nulo.");

        this.escalonador = Objects.requireNonNull(
                escalonador, "O escalonador não pode ser nulo.");

        this.percurso = new ArrayList<>();
        this.direcaoAtual = Direcao.PARADO;

        this.percurso.add(elevador.getAndarAtual());
    }

    public List<Integer> executarSimulacao() {

        while (!elevador.getRequisicoesPendentes().isEmpty()) {

            Requisicao proxima = escalonador.selecionarProximaRequisicao(
                    elevador.getAndarAtual(),
                    direcaoAtual,
                    elevador.getAndarMinimo(),
                    elevador.getAndarMaximo(),
                    elevador.getRequisicoesPendentes());

            if (proxima == null) {
                if (escalonador instanceof SCANEscalonador) {
                    avancarAteExtremo();
                    inverterDirecao();
                    continue;
                }

                throw new IllegalStateException(
                        "O escalonador não selecionou uma requisição pendente.");
            }

            if (proxima.getAndar() == elevador.getAndarAtual()) {
                atenderRequisicoesDoAndar();
                continue;
            }

            movimentarAte(proxima.getAndar());
            atenderRequisicoesDoAndar();
        }

        definirEstadoParado();
        elevador.abrirPorta();

        return List.copyOf(percurso);
    }

    private void movimentarAte(int destino) {

        if (destino > elevador.getAndarAtual()) {
            direcaoAtual = Direcao.SUBINDO;
            elevador.setEstado(new EstadoSubindo(elevador));
        } else {
            direcaoAtual = Direcao.DESCENDO;
            elevador.setEstado(new EstadoDescendo(elevador));
        }

        elevador.fecharPorta();

        while (elevador.getAndarAtual() != destino) {

            int proximoAndar = elevador.getAndarAtual()
                    + (direcaoAtual == Direcao.SUBINDO ? 1 : -1);

            elevador.setAndarAtual(proximoAndar);
            percurso.add(proximoAndar);
        }

        definirEstadoParado();
        elevador.abrirPorta();
    }

    private void avancarAteExtremo() {

        if (direcaoAtual == Direcao.PARADO) {
            direcaoAtual = Direcao.SUBINDO;
        }

        int extremo = direcaoAtual == Direcao.SUBINDO
                ? elevador.getAndarMaximo()
                : elevador.getAndarMinimo();

        if (elevador.getAndarAtual() != extremo) {
            movimentarAte(extremo);
        }
    }

    private void inverterDirecao() {

        if (direcaoAtual == Direcao.SUBINDO) {
            direcaoAtual = Direcao.DESCENDO;
        } else {
            direcaoAtual = Direcao.SUBINDO;
        }
    }

    private void atenderRequisicoesDoAndar() {

        int andarAtual = elevador.getAndarAtual();

        List<Requisicao> atendidas = elevador.getRequisicoesPendentes()
                .stream()
                .filter(r -> r.getAndar() == andarAtual)
                .toList();

        for (Requisicao requisicao : atendidas) {
            elevador.removerRequisicao(requisicao);
        }
    }

    private void definirEstadoParado() {
        elevador.setEstado(new EstadoParado(elevador));
    }

    public List<Integer> getPercurso() {
        return List.copyOf(percurso);
    }
}
