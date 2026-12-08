package br.edu.ifpb.elevador.memento;

import br.edu.ifpb.elevador.model.Chamada;
import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.strategy.EstrategiaEscalonamento;

import java.time.LocalDateTime;
import java.util.List;

// Memento do requisito extra: guarda o estado da operacao antes de uma parada de emergencia ou queda de energia
public final class RegistroEstado {

    private final int pavimento;
    private final Sentido ultimoSentido;
    private final List<Chamada> chamadasPendentes;
    private final EstrategiaEscalonamento estrategia;
    private final String motivo;
    private final LocalDateTime criadoEm;

    public RegistroEstado(
            int pavimento,
            Sentido ultimoSentido,
            List<Chamada> chamadasPendentes,
            EstrategiaEscalonamento estrategia,
            String motivo) {
        this.pavimento = pavimento;
        this.ultimoSentido = ultimoSentido;
        this.chamadasPendentes = List.copyOf(chamadasPendentes);
        this.estrategia = estrategia;
        this.motivo = motivo == null ? "" : motivo;
        this.criadoEm = LocalDateTime.now();
    }

    public int getPavimento() {
        return pavimento;
    }

    public Sentido getUltimoSentido() {
        return ultimoSentido;
    }

    public List<Chamada> getChamadasPendentes() {
        return chamadasPendentes;
    }

    public EstrategiaEscalonamento getEstrategia() {
        return estrategia;
    }

    public String getMotivo() {
        return motivo;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
