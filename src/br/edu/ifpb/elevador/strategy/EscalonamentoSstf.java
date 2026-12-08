package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.model.Chamada;
import br.edu.ifpb.elevador.model.Sentido;

import java.util.List;
import java.util.Optional;

public class EscalonamentoSstf implements EstrategiaEscalonamento {

    @Override
    public String getNome() {
        return "SSTF";
    }

    @Override
    public Optional<AlvoDeslocamento> escolherProximo(ContextoRota contexto) {
        List<Chamada> fila = contexto.getChamadasPendentes();
        if (fila.isEmpty()) {
            return Optional.empty();
        }

        int atual = contexto.getPavimentoAtual();
        Sentido sentidoReferencia = contexto.getSentidoAtual();

        Chamada melhor = fila.get(0);
        int menorDistancia = Math.abs(melhor.getPavimento() - atual);

        for (int i = 1; i < fila.size(); i++) {
            Chamada candidata = fila.get(i);
            int distancia = Math.abs(candidata.getPavimento() - atual);

            if (distancia < menorDistancia) {
                melhor = candidata;
                menorDistancia = distancia;
            } else if (distancia == menorDistancia && venceDesempate(candidata, melhor, atual, sentidoReferencia)) {
                melhor = candidata;
            }
        }

        int destino = melhor.getPavimento();
        Sentido sentido = Sentido.PARADO;
        if (destino > atual) {
            sentido = Sentido.SUBINDO;
        } else if (destino < atual) {
            sentido = Sentido.DESCENDO;
        }

        return Optional.of(AlvoDeslocamento.parada(destino, sentido));
    }

    // em empate de distancia, segue o sentido atual; se estiver parado, prioriza subir
    private boolean venceDesempate(Chamada candidata, Chamada atualMelhor, int pavimentoAtual, Sentido sentido) {
        boolean candidataAcima = candidata.getPavimento() > pavimentoAtual;
        boolean melhorAcima = atualMelhor.getPavimento() > pavimentoAtual;

        if (candidataAcima == melhorAcima) {
            return false;
        }
        if (sentido == Sentido.DESCENDO) {
            return !candidataAcima;
        }
        return candidataAcima;
    }
}
