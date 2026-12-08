package br.edu.ifpb.elevador.model;

public enum Sentido {
    SUBINDO("subindo", "^"),
    DESCENDO("descendo", "v"),
    PARADO("parado", "");

    private final String rotulo;
    private final String seta;

    Sentido(String rotulo, String seta) {
        this.rotulo = rotulo;
        this.seta = seta;
    }

    public String getRotulo() {
        return rotulo;
    }

    public String getSeta() {
        return seta;
    }

    public Sentido inverter() {
        if (this == SUBINDO) {
            return DESCENDO;
        }
        if (this == DESCENDO) {
            return SUBINDO;
        }
        return PARADO;
    }
}
