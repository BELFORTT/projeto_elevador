package br.edu.ifpb.elevador.service;

import br.edu.ifpb.elevador.model.Direcao;

public class CentralDeComando {
    private final Elevador elevador;

    public CentralDeComando(Elevador elevador) {
        if(elevador == null) {
            throw new IllegalArgumentException("O elevador não pode ser nulo"); 
        }

        this.elevador = elevador;
    }

    public void solicitarAndar(int andar) {
        if (andar < 0 || andar > elevador.getAndarMaximo()) {
            throw new IllegalArgumentException("Andar solicitado inválido: " + andar);
        }

        if (andar == elevador.getAndarAtual() && elevador.getEstado() == EstadoElevador.PARADO) {
            return;
        }

        elevador.solicitarAndar(andar);
    }

    public void chamarElevador(int andar, Direcao direcao) {
        if (andar < 0 || andar > elevador.getAndarMaximo()) {
            throw new IllegalArgumentException("Andar inválido: " + andar);
        }

        if (direcao == null) {
            throw new IllegalArgumentException("A direção não pode ser nula");
        }

        if (andar == 0 && direcao == Direcao.DESCER) {
            throw new IllegalArgumentException("Não existe pavimento antes do térreo");
        }

        if (andar == elevador.getAndarMaximo() && direcao == Direcao.SUBIR) {
            throw new IllegalArgumentException("Não existe pavimento acima do último andar");
        }

        elevador.chamarElevador(andar, direcao);
    }

    public void abrirPorta() {
        elevador.abrirPorta();
    }

    public void fecharPorta() {
        elevador.fecharPorta();
    }


}
