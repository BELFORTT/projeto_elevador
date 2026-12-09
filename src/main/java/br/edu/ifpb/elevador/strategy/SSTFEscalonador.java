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
            List<Requisicao> requisicoesPendentes
    ) {
        if (requisicoesPendentes == null) {
            throw new EscalonadorException("A lista de requisições pendentes não pode ser nula.");
        }
        if (pavimentoMinimo > pavimentoMaximo || andarAtual < pavimentoMinimo || andarAtual > pavimentoMaximo) {
            throw new EscalonadorException("Configuração de pavimentos ou andar atual inválida.");
        }
        if (requisicoesPendentes.isEmpty()) {
            return null;
        }

        return requisicoesPendentes.stream()
                .min(Comparator
                        .comparingInt((Requisicao r) -> Math.abs(r.getAndar() - andarAtual))
                        .thenComparingLong(Requisicao::getOrdemChegada))
                .orElse(null);
    }
}