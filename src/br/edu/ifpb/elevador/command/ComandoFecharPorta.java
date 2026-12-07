package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.core.CentralElevador;

public class ComandoFecharPorta implements ComandoElevador {

    private final CentralElevador central;

    public ComandoFecharPorta(CentralElevador central) {
        this.central = central;
    }

    @Override
    public void executar() {
        central.fecharPorta();
    }

    @Override
    public String descrever() {
        return "Cabina -> fechar porta";
    }
}
