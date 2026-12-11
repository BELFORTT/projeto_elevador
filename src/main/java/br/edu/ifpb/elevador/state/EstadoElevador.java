package br.edu.ifpb.elevador.state;

import br.edu.ifpb.elevador.model.Direcao;

public interface EstadoElevador {
    void solicitarAndar(int andar);

    void chamarElevador(int andar, Direcao direcao);

    void abrirPorta();

    void fecharPorta();

    void iniciarSubida();

    void iniciarDescida();

    void mover();

    void parar(boolean abrirPorta);

    String getDescricao();
}
