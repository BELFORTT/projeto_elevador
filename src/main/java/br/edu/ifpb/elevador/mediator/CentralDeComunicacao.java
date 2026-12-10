package br.edu.ifpb.elevador.mediator;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.observer.ObservadorElevador;

import java.util.List;
import java.util.Objects;

public class CentralDeComunicacao {

    private final ComandoElevador comandoElevador;

    public CentralDeComunicacao(ComandoElevador comandoElevador) {
        this.comandoElevador = Objects.requireNonNull(
                comandoElevador,
                "O comando do elevador não pode ser nulo."
        );
    }

    public void chamarElevador(int andar, Direcao direcao) {

        if (direcao == null ||
                (direcao != Direcao.SUBINDO &&
                 direcao != Direcao.DESCENDO)) {
            throw new IllegalArgumentException(
                    "A chamada externa deve ser SUBINDO ou DESCENDO."
            );
        }

        comandoElevador.registrarChamadaExterna(andar, direcao);
    }

    public void selecionarAndar(int andar) {
        comandoElevador.registrarDestinoInterno(andar);
    }

    public int consultarAndarAtual() {
        return comandoElevador.consultarAndarAtual();
    }

    public String consultarEstado() {
        return comandoElevador.consultarEstado();
    }

    public List<Requisicao> consultarRequisicoesPendentes() {
        return comandoElevador.consultarRequisicoesPendentes();
    }

    public void adicionarObservador(ObservadorElevador observador) {
        comandoElevador.adicionarObservador(observador);
    }

    public void removerObservador(ObservadorElevador observador) {
        comandoElevador.removerObservador(observador);
    }
}
