package br.edu.ifpb.elevador.state;

import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Porta;

public class EstadoSubindo extends EstadoBase {

    public EstadoSubindo(Elevador elevador, Porta porta) {
        super(elevador, porta);
    }

    @Override
    public void abrirPorta() {
        throw new IllegalStateException("Não é possível abrir a porta enquanto o elevador está subindo.");
    }

    @Override
    public void fecharPorta() {
    }

    @Override
    public void iniciarSubida() {
    }

    @Override
    public void iniciarDescida() {
        throw new IllegalStateException("O elevador precisa parar antes de descer.");
    }

    @Override
    public void mover() {
        elevador.avancarUmAndar();
    }

    @Override
    public void parar(boolean abrirPorta) {
        finalizarMovimento(abrirPorta);
    }

    @Override
    public String getDescricao() {
        return "Subindo";
    }
}
