package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.model.Chamada;
import br.edu.ifpb.elevador.model.Sentido;

import java.util.List;
import java.util.Optional;

public class EscalonamentoFcfs implements EstrategiaEscalonamento {

    @Override
    public String getNome() {
        return "FCFS";
    }

    @Override
    public Optional<AlvoDeslocamento> escolherProximo(ContextoRota contexto) {
        List<Chamada> fila = contexto.getChamadasPendentes();
        if (fila.isEmpty()) {
            return Optional.empty();
        }

        int destino = fila.get(0).getPavimento();
        int atual = contexto.getPavimentoAtual();

        Sentido sentido = Sentido.PARADO;
        if (destino > atual) {
            sentido = Sentido.SUBINDO;
        } else if (destino < atual) {
            sentido = Sentido.DESCENDO;
        }

        return Optional.of(AlvoDeslocamento.parada(destino, sentido));
    }
}
