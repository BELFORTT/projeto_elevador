package br.edu.ifpb.elevador.observer;

import br.edu.ifpb.elevador.model.Chamada;
import br.edu.ifpb.elevador.model.Sentido;

import java.util.List;

public final class EventoElevador {

    private final TipoEvento tipo;
    private final int pavimentoAtual;
    private final Sentido sentido;
    private final boolean portaAberta;
    private final List<Chamada> filaPendente;
    private final String detalhe;

    public EventoElevador(
            TipoEvento tipo,
            int pavimentoAtual,
            Sentido sentido,
            boolean portaAberta,
            List<Chamada> filaPendente,
            String detalhe) {
        this.tipo = tipo;
        this.pavimentoAtual = pavimentoAtual;
        this.sentido = sentido;
        this.portaAberta = portaAberta;
        this.filaPendente = List.copyOf(filaPendente);
        this.detalhe = detalhe == null ? "" : detalhe;
    }

    public TipoEvento getTipo() {
        return tipo;
    }

    public int getPavimentoAtual() {
        return pavimentoAtual;
    }

    public Sentido getSentido() {
        return sentido;
    }

    public boolean isPortaAberta() {
        return portaAberta;
    }

    public List<Chamada> getFilaPendente() {
        return filaPendente;
    }

    public String getDetalhe() {
        return detalhe;
    }
}
