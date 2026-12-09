package br.edu.ifpb.elevador.mediator;

import br.edu.ifpb.elevador.model.Direcao;

public class PainelPavimento {

    private final CentralDeComunicacao mediador;

    public PainelPavimento(CentralDeComunicacao mediador) {
        this.mediador = mediador;
    }

    public void pressionarSubir(int andar) {
        mediador.chamarElevador(andar, Direcao.SUBINDO);
    }

    public void pressionarDescer(int andar) {
        mediador.chamarElevador(andar, Direcao.DESCENDO);
    }
}