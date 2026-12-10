package br.edu.ifpb.elevador.mediator;

import java.util.Objects;

public class PainelCabine {

    private final CentralDeComunicacao mediador;

    public PainelCabine(CentralDeComunicacao mediador) {
        this.mediador = Objects.requireNonNull(
                mediador,
                "O mediador não pode ser nulo."
        );
    }

    public void selecionarAndar(int andar) {
        mediador.selecionarAndar(andar);
    }
}
