package br.edu.ifpb.elevador.state;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Elevador;

public class EstadoDescendo implements EstadoElevador {

    private final Elevador elevador;

    public EstadoDescendo(Elevador elevador) {
        if (elevador == null) {
            throw new IllegalArgumentException(
                    "O elevador não pode ser nulo.");
        }

        this.elevador = elevador;
    }

    @Override
    public void solicitarAndar(int andar) {
        elevador.registrarRequisicaoInterna(andar);
    }

    @Override
    public void chamarElevador(int andar, Direcao direcao) {
        elevador.registrarRequisicaoExterna(andar, direcao);
    }

    @Override
    public void abrirPorta() {
        throw new IllegalStateException(
                "Não é possível abrir a porta enquanto o elevador está descendo.");
    }

    @Override
    public void fecharPorta() {
        elevador.fecharPortaFisicamente();
    }

    @Override
    public String getDescricao() {
        return "Descendo";
    }
}
