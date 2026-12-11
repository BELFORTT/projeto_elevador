package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.mediator.ComandoElevador;

import java.util.Objects;

public class AbrirPortaCommand implements Comando {
    private final ComandoElevador central;

    public AbrirPortaCommand(ComandoElevador central) {
        this.central = Objects.requireNonNull(central, "A central de comando não pode ser nula.");
    }

    @Override
    public void executar() {
        central.abrirPorta();
    }

    @Override
    public String descrever() {
        return "abrir porta";
    }
}
