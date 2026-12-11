package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.mediator.ComandoElevador;

import java.util.Objects;

public class FecharPortaCommand implements Comando {
    private final ComandoElevador central;

    public FecharPortaCommand(ComandoElevador central) {
        this.central = Objects.requireNonNull(central, "A central de comando não pode ser nula.");
    }

    @Override
    public void executar() {
        central.fecharPorta();
    }

    @Override
    public String descrever() {
        return "fechar porta";
    }
}
