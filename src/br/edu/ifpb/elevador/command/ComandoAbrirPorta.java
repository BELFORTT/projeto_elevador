package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.core.CentralElevador;

public class ComandoAbrirPorta implements ComandoElevador {

    private final CentralElevador central;

    public ComandoAbrirPorta(CentralElevador central) {
        this.central = central;
    }

    @Override
    public void executar() {
        central.abrirPorta();
    }

    @Override
    public String descrever() {
        return "Cabina -> abrir porta";
    }
}
