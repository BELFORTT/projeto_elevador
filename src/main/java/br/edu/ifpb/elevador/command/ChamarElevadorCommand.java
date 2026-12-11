package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.mediator.ComandoElevador;
import br.edu.ifpb.elevador.model.Direcao;

import java.util.Objects;

public class ChamarElevadorCommand implements Comando {
    private final ComandoElevador central;
    private final int andar;
    private final Direcao direcao;

    public ChamarElevadorCommand(ComandoElevador central, int andar, Direcao direcao) {
        this.central = Objects.requireNonNull(central, "A central de comando não pode ser nula.");
        this.direcao = Objects.requireNonNull(direcao, "A direção não pode ser nula.");
        this.andar = andar;
    }

    @Override
    public void executar() {
        central.registrarChamadaExterna(andar, direcao);
    }

    @Override
    public String descrever() {
        return "chamada andar " + andar + " (" + direcao + ")";
    }
}
