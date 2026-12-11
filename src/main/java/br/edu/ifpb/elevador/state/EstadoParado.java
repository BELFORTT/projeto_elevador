package br.edu.ifpb.elevador.state;

import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Porta;

public class EstadoParado extends EstadoBase {

    public EstadoParado(Elevador elevador, Porta porta) {
        super(elevador, porta);
    }

    @Override
    public void abrirPorta() {
        if (porta.isFechada()) {
            porta.abrir();
            elevador.notificar("Porta aberta");
        }
    }

    @Override
    public void fecharPorta() {
        if (porta.isAberta()) {
            porta.fechar();
            elevador.notificar("Porta fechada");
        }
    }

    @Override
    public void iniciarSubida() {
        fecharPorta();
        elevador.alterarEstado(new EstadoSubindo(elevador, porta), "Subida iniciada");
    }

    @Override
    public void iniciarDescida() {
        fecharPorta();
        elevador.alterarEstado(new EstadoDescendo(elevador, porta), "Descida iniciada");
    }

    @Override
    public void mover() {
        throw new IllegalStateException("Elevador parado não pode se deslocar.");
    }

    @Override
    public void parar(boolean abrirPorta) {
        if (abrirPorta) {
            abrirPorta();
        }
    }

    @Override
    public String getDescricao() {
        return "Parado";
    }
}
