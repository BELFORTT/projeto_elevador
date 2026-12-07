package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.model.Chamada;
import br.edu.ifpb.elevador.model.Sentido;

import java.util.List;

public final class ContextoRota {

    private final int pavimentoAtual;
    private final int ultimoPavimento;
    private final Sentido sentidoAtual;
    private final List<Chamada> chamadasPendentes;

    public ContextoRota(
            int pavimentoAtual,
            int ultimoPavimento,
            Sentido sentidoAtual,
            List<Chamada> chamadasPendentes) {
        this.pavimentoAtual = pavimentoAtual;
        this.ultimoPavimento = ultimoPavimento;
        this.sentidoAtual = sentidoAtual;
        this.chamadasPendentes = List.copyOf(chamadasPendentes);
    }

    public int getPavimentoAtual() {
        return pavimentoAtual;
    }

    public int getUltimoPavimento() {
        return ultimoPavimento;
    }

    public Sentido getSentidoAtual() {
        return sentidoAtual;
    }

    public List<Chamada> getChamadasPendentes() {
        return chamadasPendentes;
    }
}
