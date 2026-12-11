package br.edu.ifpb.elevador.mediator;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.observer.ObservadorElevador;

import java.util.List;

public interface ComandoElevador {
    void registrarChamadaExterna(int andar, Direcao direcao);

    void registrarDestinoInterno(int andar);

    void abrirPorta();

    void fecharPorta();

    int consultarAndarAtual();

    String consultarEstado();

    boolean isPortaAberta();

    List<Requisicao> consultarRequisicoesPendentes();

    void adicionarObservador(ObservadorElevador observador);

    void removerObservador(ObservadorElevador observador);
}
