package br.edu.ifpb.elevador.model;

public class Porta {
    private boolean aberta;

    public Porta() {
        this.aberta = true;
    }

    public boolean isAberta() {
        return aberta;
    }

    public boolean isFechada() {
        return !aberta;
    }

    public void abrir() {
        aberta = true;
    }

    public void fechar() {
        aberta = false;
    }
}
