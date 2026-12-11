package br.edu.ifpb.elevador.mediator;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.observer.ObservadorElevador;

import java.util.List;

public interface MediadorPaineis {
    void registrarSupervisao(PainelSupervisao painel);

    void enviarDestinoInterno(String origem, int andar);

    void enviarChamadaExterna(String origem, int andar, Direcao direcao);

    void solicitarAberturaPorta(String origem);

    void solicitarFechamentoPorta(String origem);

    int consultarAndarAtual();

    String consultarEstado();

    boolean isPortaAberta();

    List<Requisicao> consultarRequisicoesPendentes();

    List<String> consultarHistoricoComandos();

    void adicionarObservador(ObservadorElevador observador);

    void removerObservador(ObservadorElevador observador);
}
