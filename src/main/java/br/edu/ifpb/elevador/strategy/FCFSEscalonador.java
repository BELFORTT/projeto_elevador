package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.exception.EscalonadorException;
import br.edu.ifpb.elevador.model.Requisicao;

import java.util.Comparator;
import java.util.List;

public class FCFSEscalonador implements Escalonador {

    @Override
    public Requisicao selecionarProximaRequisicao(
            int andarAtual,
            br.edu.ifpb.elevador.model.Direcao direcaoAtual,
            int pavimentoMinimo,
            int pavimentoMaximo,
            List<Requisicao> requisicoesPendentes) {

        validarParametros(
                andarAtual,
                pavimentoMinimo,
                pavimentoMaximo,
                requisicoesPendentes
        );

        if (requisicoesPendentes.isEmpty()) {
            return null;
        }

        return requisicoesPendentes.stream()
                .min(Comparator.comparingLong(
                        Requisicao::getOrdemChegada))
                .orElse(null);
    }

    protected void validarParametros(
            int andarAtual,
            int pavimentoMinimo,
            int pavimentoMaximo,
            List<Requisicao> requisicoesPendentes) {

        if (requisicoesPendentes == null) {
            throw new EscalonadorException(
                    "A lista de requisições não pode ser nula.");
        }

        if (pavimentoMinimo > pavimentoMaximo) {
            throw new EscalonadorException(
                    "Pavimento mínimo não pode ser maior que o máximo.");
        }

        if (andarAtual < pavimentoMinimo
                || andarAtual > pavimentoMaximo) {
            throw new EscalonadorException(
                    "Andar atual fora dos limites do edifício.");
        }

        for (Requisicao requisicao : requisicoesPendentes) {
            if (requisicao == null
                    || requisicao.getAndar() < pavimentoMinimo
                    || requisicao.getAndar() > pavimentoMaximo) {
                throw new EscalonadorException(
                        "Existe uma requisição inválida na lista.");
            }
        }
    }
}
