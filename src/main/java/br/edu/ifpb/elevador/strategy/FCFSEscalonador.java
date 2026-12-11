package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;

import java.util.Comparator;
import java.util.List;

public class FCFSEscalonador implements Escalonador {

    @Override
    public Requisicao selecionarProximaRequisicao(
            int andarAtual,
            Direcao direcaoAtual,
            int pavimentoMinimo,
            int pavimentoMaximo,
            List<Requisicao> requisicoesPendentes) {
        ValidacaoEscalonador.validar(andarAtual, pavimentoMinimo, pavimentoMaximo, requisicoesPendentes);

        return requisicoesPendentes.stream()
                .min(Comparator.comparingLong(Requisicao::getOrdemChegada))
                .orElse(null);
    }
}
