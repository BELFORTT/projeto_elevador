package br.edu.ifpb.elevador.mediator;

public class PainelCabine {

    private final CentralDeComunicacao mediador;

    public PainelCabine(CentralDeComunicacao mediador) {
        this.mediador = mediador;
    }

    public void selecionarAndar(int andar) {
        mediador.selecionarAndar(andar);
    }
}