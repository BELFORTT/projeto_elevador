package br.edu.ifpb.elevador.model;

import br.edu.ifpb.elevador.exception.PavimentoInvalidoException;

import java.util.Objects;

public final class Chamada {

    private final int pavimento;
    private final OrigemChamada origem;
    private final Sentido sentidoDesejado;

    private Chamada(int pavimento, OrigemChamada origem, Sentido sentidoDesejado) {
        this.pavimento = pavimento;
        this.origem = origem;
        this.sentidoDesejado = sentidoDesejado;
    }

    public static Chamada interna(int pavimento, int ultimoPavimento) {
        validarIntervalo(pavimento, ultimoPavimento);
        return new Chamada(pavimento, OrigemChamada.CABINA, Sentido.PARADO);
    }

    public static Chamada externa(int pavimento, Sentido sentido, int ultimoPavimento) {
        validarIntervalo(pavimento, ultimoPavimento);
        if (sentido == null || sentido == Sentido.PARADO) {
            throw new PavimentoInvalidoException("Chamada externa precisa informar subida ou descida.");
        }
        // no terreo so existe botao de subir; no ultimo andar, so de descer
        if (pavimento == 0 && sentido == Sentido.DESCENDO) {
            throw new PavimentoInvalidoException("Nao e possivel pedir descida a partir do terreo.");
        }
        if (pavimento == ultimoPavimento && sentido == Sentido.SUBINDO) {
            throw new PavimentoInvalidoException("Nao e possivel pedir subida a partir do ultimo pavimento.");
        }
        return new Chamada(pavimento, OrigemChamada.EXTERNA, sentido);
    }

    private static void validarIntervalo(int pavimento, int ultimoPavimento) {
        if (pavimento < 0 || pavimento > ultimoPavimento) {
            throw new PavimentoInvalidoException(
                    "Pavimento " + pavimento + " fora do limite permitido (0 a " + ultimoPavimento + ").");
        }
    }

    public int getPavimento() {
        return pavimento;
    }

    public OrigemChamada getOrigem() {
        return origem;
    }

    public Sentido getSentidoDesejado() {
        return sentidoDesejado;
    }

    public boolean ehExterna() {
        return origem == OrigemChamada.EXTERNA;
    }

    public String formatarCurto() {
        if (ehExterna()) {
            return pavimento + sentidoDesejado.getSeta();
        }
        return String.valueOf(pavimento);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Chamada outra)) {
            return false;
        }
        return pavimento == outra.pavimento
                && origem == outra.origem
                && sentidoDesejado == outra.sentidoDesejado;
    }

    @Override
    public int hashCode() {
        return Objects.hash(pavimento, origem, sentidoDesejado);
    }

    @Override
    public String toString() {
        return formatarCurto();
    }
}
