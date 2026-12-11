package br.edu.ifpb.elevador.model;

import java.util.Objects;

public class Requisicao {
    private final int andar;
    private final Direcao direcaoDesejada;
    private final boolean origemInterna;
    private final long ordemChegada;
    private int ciclosEspera;

    public Requisicao(int andar, Direcao direcaoDesejada, boolean origemInterna, long ordemChegada) {
        if (ordemChegada <= 0) {
            throw new IllegalArgumentException("A ordem de chegada deve ser positiva.");
        }
        this.andar = andar;
        this.direcaoDesejada = direcaoDesejada != null ? direcaoDesejada : Direcao.NENHUMA;
        this.origemInterna = origemInterna;
        this.ordemChegada = ordemChegada;
        this.ciclosEspera = 0;
    }

    public int getAndar() {
        return andar;
    }

    public Direcao getDirecaoDesejada() {
        return direcaoDesejada;
    }

    public boolean isOrigemInterna() {
        return origemInterna;
    }

    public long getOrdemChegada() {
        return ordemChegada;
    }

    public int getCiclosEspera() {
        return ciclosEspera;
    }

    public void incrementarEspera() {
        this.ciclosEspera++;
    }

    public boolean mesmaSolicitacao(Requisicao outra) {
        return outra != null
                && andar == outra.andar
                && origemInterna == outra.origemInterna
                && direcaoDesejada == outra.direcaoDesejada;
    }

    public String etiqueta() {
        if (origemInterna) {
            return String.valueOf(andar);
        }
        return andar + (direcaoDesejada == Direcao.SUBINDO ? "^" : "v");
    }

    @Override
    public String toString() {
        return etiqueta();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Requisicao that)) return false;
        return andar == that.andar
                && origemInterna == that.origemInterna
                && ordemChegada == that.ordemChegada
                && direcaoDesejada == that.direcaoDesejada;
    }

    @Override
    public int hashCode() {
        return Objects.hash(andar, direcaoDesejada, origemInterna, ordemChegada);
    }
}
