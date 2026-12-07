package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.core.CentralElevador;
import br.edu.ifpb.elevador.model.Sentido;

public class ComandoChamarPavimento implements ComandoElevador {

    private final CentralElevador central;
    private final int pavimento;
    private final Sentido sentido;

    public ComandoChamarPavimento(CentralElevador central, int pavimento, Sentido sentido) {
        this.central = central;
        this.pavimento = pavimento;
        this.sentido = sentido;
    }

    @Override
    public void executar() {
        central.registrarChamadaExterna(pavimento, sentido);
    }

    @Override
    public String descrever() {
        return "Externo -> andar " + pavimento + sentido.getSeta();
    }
}
