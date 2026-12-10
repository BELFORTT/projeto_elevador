package br.edu.ifpb.elevador.io;

public class ConfiguracaoCenario {
    private final int quantidadePavimentos;
    private final int andarInicial;
    private final String algoritmo;

    public ConfiguracaoCenario(int quantidadePavimentos, int andarInicial, String algoritmo) {
        if (quantidadePavimentos < 1) {
            throw new IllegalArgumentException("A quantidade de pavimentos deve ser positiva");
        }

        if (andarInicial < 0 || andarInicial >= quantidadePavimentos) {
            throw new IllegalArgumentException("O andar escolhido é inválido");
        }

        if (algoritmo == null || algoritmo.isBlank()) {
            throw new IllegalArgumentException("O algoritmo escolhido é inválido");
        }

        this.quantidadePavimentos = quantidadePavimentos;
        this.andarInicial = andarInicial;
        this.algoritmo = algoritmo;
    }

    public int getQuantidadePavimentos() {
        return quantidadePavimentos;
    }

    public int getAndarInicial() {
        return andarInicial;
    }

    public String getAlgoritmo() {
        return algoritmo;
    }
}
