package br.edu.ifpb.elevador.mediator;

import java.util.Objects;

public class PainelCabine {
    private static final String ORIGEM = "Cabine";
    private final MediadorPaineis mediador;

    public PainelCabine(MediadorPaineis mediador) {
        this.mediador = Objects.requireNonNull(mediador, "O mediador não pode ser nulo.");
    }

    public void selecionarAndar(int andar) {
        mediador.enviarDestinoInterno(ORIGEM, andar);
    }

    public void pressionarAbrirPorta() {
        mediador.solicitarAberturaPorta(ORIGEM);
    }

    public void pressionarFecharPorta() {
        mediador.solicitarFechamentoPorta(ORIGEM);
    }
}
