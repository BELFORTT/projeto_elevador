
package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.exception.EscalonadorException;
import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;

import java.util.Comparator;
import java.util.List;

public class SSTFEscalonador implements Escalonador {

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

        for (Requisicao requisicao : requisicoesPendentes) {
            if (requisicao == null
                    || requisicao.getAndar() < pavimentoMinimo
                    || requisicao.getAndar() > pavimentoMaximo) {
                throw new EscalonadorException(
                        "Existe uma requisição inválida na lista.");
            }
        }

        Direcao direcaoPreferencial =
                (direcaoAtual == Direcao.DESCENDO)
                        ? Direcao.DESCENDO
                        : Direcao.SUBINDO;

        return requisicoesPendentes.stream()
                .min(Comparator
                        .comparingInt((Requisicao r) ->
                                Math.abs(r.getAndar() - andarAtual))
                        .thenComparingInt(r ->
                                prioridadeDirecao(
                                        r.getAndar(),
                                        andarAtual,
                                        direcaoPreferencial))
                        .thenComparingLong(Requisicao::getOrdemChegada))
                .orElse(null);
    }

    private int prioridadeDirecao(
            int andarRequisicao,
            int andarAtual,
            Direcao direcaoPreferencial) {

        boolean mesmaDirecao =
                direcaoPreferencial == Direcao.SUBINDO
                        ? andarRequisicao >= andarAtual
                        : andarRequisicao <= andarAtual;

        return mesmaDirecao ? 0 : 1;
    }
}
