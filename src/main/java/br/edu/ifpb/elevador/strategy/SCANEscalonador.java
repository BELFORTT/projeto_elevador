package br.edu.ifpb.elevador.strategy;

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
        ValidacaoEscalonador.validar(andarAtual, pavimentoMinimo, pavimentoMaximo, requisicoesPendentes);

        if (requisicoesPendentes.isEmpty()) {
            return null;
        }

        Direcao sentido = direcaoAtual == Direcao.DESCENDO ? Direcao.DESCENDO : Direcao.SUBINDO;

        if (sentido == Direcao.SUBINDO) {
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
                        .comparingInt(Requisicao::getAndar).reversed()
                        .thenComparingLong(Requisicao::getOrdemChegada))
                .orElse(null);
    }

    @Override
    public boolean percorreAteExtremo() {
        return true;
    }
}
