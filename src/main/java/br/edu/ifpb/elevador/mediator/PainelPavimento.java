package br.edu.ifpb.elevador.mediator;

import br.edu.ifpb.elevador.model.Direcao;

import java.util.Objects;

public class PainelPavimento {
    private final MediadorPaineis mediador;

    public PainelPavimento(MediadorPaineis mediador) {
        this.mediador = Objects.requireNonNull(mediador, "O mediador não pode ser nulo.");
    }

    public void pressionarSubir(int andar) {
        mediador.enviarChamadaExterna("Pavimento " + andar, andar, Direcao.SUBINDO);
    }

    public void pressionarDescer(int andar) {
        mediador.enviarChamadaExterna("Pavimento " + andar, andar, Direcao.DESCENDO);
    }
}
