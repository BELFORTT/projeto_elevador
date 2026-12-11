package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.exception.EscalonadorException;
import br.edu.ifpb.elevador.model.Requisicao;

import java.util.List;

final class ValidacaoEscalonador {

    private ValidacaoEscalonador() {
    }

    static void validar(
            int andarAtual,
            int pavimentoMinimo,
            int pavimentoMaximo,
            List<Requisicao> requisicoesPendentes) {
        if (requisicoesPendentes == null) {
            throw new EscalonadorException("A lista de requisições não pode ser nula.");
        }
        if (pavimentoMinimo > pavimentoMaximo) {
            throw new EscalonadorException("Pavimento mínimo não pode ser maior que o máximo.");
        }
        if (andarAtual < pavimentoMinimo || andarAtual > pavimentoMaximo) {
            throw new EscalonadorException("Andar atual fora dos limites do edifício.");
        }
        for (Requisicao requisicao : requisicoesPendentes) {
            if (requisicao == null
                    || requisicao.getAndar() < pavimentoMinimo
                    || requisicao.getAndar() > pavimentoMaximo) {
                throw new EscalonadorException("Existe uma requisição inválida na lista.");
            }
        }
    }
}
