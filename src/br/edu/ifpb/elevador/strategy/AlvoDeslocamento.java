package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.model.Sentido;

public final class AlvoDeslocamento {

    private final int pavimento;
    private final Sentido sentidoAposChegada;
    private final boolean apenasInversao;

    private AlvoDeslocamento(int pavimento, Sentido sentidoAposChegada, boolean apenasInversao) {
        this.pavimento = pavimento;
        this.sentidoAposChegada = sentidoAposChegada;
        this.apenasInversao = apenasInversao;
    }

    public static AlvoDeslocamento parada(int pavimento, Sentido sentidoAtual) {
        return new AlvoDeslocamento(pavimento, sentidoAtual, false);
    }

    // usado por algoritmos como SCAN quando precisa ir ate o extremo (0 ou ultimo) so para inverter
    public static AlvoDeslocamento inversao(int pavimentoExtremo, Sentido proximoSentido) {
        return new AlvoDeslocamento(pavimentoExtremo, proximoSentido, true);
    }

    public int getPavimento() {
        return pavimento;
    }

    public Sentido getSentidoAposChegada() {
        return sentidoAposChegada;
    }

    public boolean ehApenasInversao() {
        return apenasInversao;
    }
}
