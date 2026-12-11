package br.edu.ifpb.elevador.strategy;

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
        ValidacaoEscalonador.validar(andarAtual, pavimentoMinimo, pavimentoMaximo, requisicoesPendentes);

        Direcao preferencia = direcaoAtual == Direcao.DESCENDO ? Direcao.DESCENDO : Direcao.SUBINDO;

        return requisicoesPendentes.stream()
                .min(Comparator
                        .comparingInt((Requisicao r) -> Math.abs(r.getAndar() - andarAtual))
                        .thenComparingInt(r -> pesoDirecao(r.getAndar(), andarAtual, preferencia))
                        .thenComparingLong(Requisicao::getOrdemChegada))
                .orElse(null);
    }

    private int pesoDirecao(int andarDestino, int andarAtual, Direcao preferencia) {
        boolean mesmoSentido = preferencia == Direcao.SUBINDO
                ? andarDestino >= andarAtual
                : andarDestino <= andarAtual;
        return mesmoSentido ? 0 : 1;
    }
}
