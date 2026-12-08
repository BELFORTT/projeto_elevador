package br.edu.ifpb.elevador.model;

public class Porta {

    private boolean aberta;

    public Porta(boolean abertaInicialmente) {
        this.aberta = abertaInicialmente;
    }

    public boolean estaAberta() {
        return aberta;
    }

    public boolean abrir() {
        if (aberta) {
            return false;
        }
        aberta = true;
        return true;
    }

    public boolean fechar() {
        if (!aberta) {
            return false;
        }
        aberta = false;
        return true;
    }
}
