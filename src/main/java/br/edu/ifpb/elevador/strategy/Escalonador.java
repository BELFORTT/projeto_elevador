package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;

import java.util.List;

public interface Escalonador {
    Requisicao selecionarProximaRequisicao(
            int andarAtual,
            Direcao direcaoAtual,
            int pavimentoMinimo,
            int pavimentoMaximo,
            List<Requisicao> requisicoesPendentes
    );

    default boolean percorreAteExtremo() {
        return false;
    }

    default boolean consideraDirecaoNaParada() {
        return false;
    }
}
