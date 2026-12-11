package br.edu.ifpb.elevador.state;

import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Porta;

public class EstadoDescendo extends EstadoBase {

    public EstadoDescendo(Elevador elevador, Porta porta) {
        super(elevador, porta);
    }

    @Override
    public void abrirPorta() {
        throw new IllegalStateException("Não é possível abrir a porta enquanto o elevador está descendo.");
    }

    @Override
    public void fecharPorta() {
    }

    @Override
    public void iniciarSubida() {
        throw new IllegalStateException("O elevador precisa parar antes de subir.");
    }

    @Override
    public void iniciarDescida() {
    }

    @Override
    public void mover() {
        elevador.recuarUmAndar();
    }

    @Override
    public void parar(boolean abrirPorta) {
        finalizarMovimento(abrirPorta);
    }

    @Override
    public String getDescricao() {
        return "Descendo";
    }
}
