package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.exception.EscalonadorException;
import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;

import java.util.Comparator;
import java.util.List;

public class SCANEscalonador implements Escalonador {

    @Override
    public Requisicao selecionarProximaRequisicao(
            int andarAtual,
            Direcao direcaoAtual,
            int pavimentoMinimo,
            int pavimentoMaximo,
            List<Requisicao> requisicoesPendentes) {

        if (requisicoesPendentes == null) {
            throw new EscalonadorException(
                    "A lista de requisições não pode ser nula.");
        }

        if (pavimentoMinimo > pavimentoMaximo
                || andarAtual < pavimentoMinimo
                || andarAtual > pavimentoMaximo) {
            throw new EscalonadorException(
                    "Configuração de pavimentos ou andar atual inválida.");
        }

        if (requisicoesPendentes.isEmpty()) {
            return null;
        }

        Direcao direcaoEfetiva = direcaoAtual;

        if (direcaoEfetiva == null
                || direcaoEfetiva == Direcao.PARADO
                || direcaoEfetiva == Direcao.NENHUMA) {
            direcaoEfetiva = Direcao.SUBINDO;
        }

        if (direcaoEfetiva == Direcao.SUBINDO) {

            return requisicoesPendentes.stream()
                    .filter(r -> r.getAndar() >= andarAtual)
                    .min(Comparator
                            .comparingInt(Requisicao::getAndar)
                            .thenComparingLong(Requisicao::getOrdemChegada))
                    .orElse(null);
        }

        return requisicoesPendentes.stream()
                .filter(r -> r.getAndar() <= andarAtual)
                .min(Comparator
                        .comparingInt(
                                (Requisicao r) ->
                                        Math.abs(r.getAndar() - andarAtual))
                        .thenComparingLong(Requisicao::getOrdemChegada))
                .orElse(null);
    }
}
