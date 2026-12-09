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

        Direcao direcaoEfetiva = (direcaoAtual == null || direcaoAtual == Direcao.PARADO || direcaoAtual == Direcao.NENHUMA)
                ? Direcao.SUBINDO
                : direcaoAtual;

        if (direcaoEfetiva == Direcao.SUBINDO) {
            List<Requisicao> acima = requisicoesPendentes.stream()
                    .filter(r -> r.getAndar() >= andarAtual)
                    .filter(r -> r.isOrigemInterna() || r.getDirecaoDesejada() != Direcao.DESCENDO)
                    .sorted(Comparator
                            .comparingInt(Requisicao::getAndar)
                            .thenComparingLong(Requisicao::getOrdemChegada))
                    .toList();

            if (!acima.isEmpty()) {
                return acima.get(0);
            }
            // Sem chamadas elegíveis acima: sinaliza ida até o extremo superior para inverter
            return new Requisicao(pavimentoMaximo, Direcao.DESCENDO, false, Long.MAX_VALUE);
        } else {
            List<Requisicao> abaixo = requisicoesPendentes.stream()
                    .filter(r -> r.getAndar() <= andarAtual)
                    .filter(r -> r.isOrigemInterna() || r.getDirecaoDesejada() != Direcao.SUBINDO)
                    .sorted(Comparator
                            .comparingInt((Requisicao r) -> Math.abs(r.getAndar() - andarAtual))
                            .thenComparingLong(Requisicao::getOrdemChegada))
                    .toList();

            if (!abaixo.isEmpty()) {
                return abaixo.get(0);
            }
            // Sem chamadas elegíveis abaixo: sinaliza ida até o extremo inferior para inverter
            return new Requisicao(pavimentoMinimo, Direcao.SUBINDO, false, Long.MAX_VALUE);
        }
    }
}