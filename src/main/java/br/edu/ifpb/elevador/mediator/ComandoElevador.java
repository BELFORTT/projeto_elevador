package br.edu.ifpb.elevador.mediator;

import br.edu.ifpb.elevador.model.Direcao;

public interface ComandoElevador {

    void registrarChamadaExterna(int andar, Direcao direcao);

    void registrarDestinoInterno(int andar);

    int consultarAndarAtual();

    String consultarEstado();
}
