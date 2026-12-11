package br.edu.ifpb.elevador.service;

import br.edu.ifpb.elevador.mediator.ComandoElevador;
import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.observer.ObservadorElevador;

import java.util.List;
import java.util.Objects;

public class CentralDeComando implements ComandoElevador {
    private final Elevador elevador;

    public CentralDeComando(Elevador elevador) {
        this.elevador = Objects.requireNonNull(elevador, "O elevador não pode ser nulo.");
    }

    @Override
    public void registrarDestinoInterno(int andar) {
        elevador.solicitarAndar(andar);
    }

    @Override
    public void registrarChamadaExterna(int andar, Direcao direcao) {
        elevador.chamarElevador(andar, direcao);
    }

    @Override
    public void abrirPorta() {
        elevador.abrirPorta();
    }

    @Override
    public void fecharPorta() {
        elevador.fecharPorta();
    }

    @Override
    public int consultarAndarAtual() {
        return elevador.getAndarAtual();
    }

    @Override
    public String consultarEstado() {
        return elevador.getEstado().getDescricao();
    }

    @Override
    public boolean isPortaAberta() {
        return elevador.isPortaAberta();
    }

    @Override
    public List<Requisicao> consultarRequisicoesPendentes() {
        return elevador.getRequisicoesPendentes();
    }

    @Override
    public void adicionarObservador(ObservadorElevador observador) {
        elevador.adicionarObservador(observador);
    }

    @Override
    public void removerObservador(ObservadorElevador observador) {
        elevador.removerObservador(observador);
    }
}
