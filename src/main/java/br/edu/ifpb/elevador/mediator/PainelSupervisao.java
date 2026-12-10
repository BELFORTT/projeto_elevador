package br.edu.ifpb.elevador.mediator;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.observer.ObservadorElevador;

import java.util.List;
import java.util.Objects;

public class PainelSupervisao implements ObservadorElevador {

    private final CentralDeComunicacao mediador;

    private int andarAtual;
    private String estadoAtual;

    public PainelSupervisao(CentralDeComunicacao mediador) {
        this.mediador = Objects.requireNonNull(
                mediador,
                "O mediador não pode ser nulo."
        );

        this.andarAtual = mediador.consultarAndarAtual();
        this.estadoAtual = mediador.consultarEstado();

        this.mediador.adicionarObservador(this);
    }

    public int consultarAndarAtual() {
        return andarAtual;
    }

    public String consultarEstado() {
        return estadoAtual;
    }

    public List<Requisicao> consultarRequisicoesPendentes() {
        return mediador.consultarRequisicoesPendentes();
    }

    public void registrarDestinoInterno(int andar) {
        mediador.selecionarAndar(andar);
    }

    public void registrarChamadaExterna(int andar, Direcao direcao) {
        mediador.chamarElevador(andar, direcao);
    }

    @Override
    public void atualizar(int andarAtual, String estadoAtual) {
        this.andarAtual = andarAtual;
        this.estadoAtual = estadoAtual;
    }
}
