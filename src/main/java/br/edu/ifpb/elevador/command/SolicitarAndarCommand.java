package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.mediator.ComandoElevador;

import java.util.Objects;

public class SolicitarAndarCommand implements Comando {
    private final ComandoElevador central;
    private final int andar;

    public SolicitarAndarCommand(ComandoElevador central, int andar) {
        this.central = Objects.requireNonNull(central, "A central de comando não pode ser nula.");
        this.andar = andar;
    }

    @Override
    public void executar() {
        central.registrarDestinoInterno(andar);
    }

    @Override
    public String descrever() {
        return "andar " + andar;
    }
}
