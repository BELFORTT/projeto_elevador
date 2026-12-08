package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.core.CentralElevador;

public class ComandoSolicitarAndar implements ComandoElevador {

    private final CentralElevador central;
    private final int pavimento;

    public ComandoSolicitarAndar(CentralElevador central, int pavimento) {
        this.central = central;
        this.pavimento = pavimento;
    }

    @Override
    public void executar() {
        central.registrarChamadaInterna(pavimento);
    }

    @Override
    public String descrever() {
        return "Cabina -> andar " + pavimento;
    }
}
