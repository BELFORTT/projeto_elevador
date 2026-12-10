package br.edu.ifpb.elevador.service;

import java.util.List;

import br.edu.ifpb.elevador.mediator.ComandoElevador;
import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.observer.ObservadorElevador;

public class CentralDeComando implements ComandoElevador {

    private final Elevador elevador;

    public CentralDeComando(Elevador elevador) {
        if (elevador == null) {
            throw new IllegalArgumentException(
                    "O elevador não pode ser nulo.");
        }

        this.elevador = elevador;
    }

    public void solicitarAndar(int andar) {
        validarAndar(andar);
        elevador.solicitarAndar(andar);
    }

    public void chamarElevador(int andar, Direcao direcao) {
        registrarChamadaExterna(andar, direcao);
    }

    public void abrirPorta() {
        elevador.abrirPorta();
    }

    public void fecharPorta() {
        elevador.fecharPorta();
    }

    @Override
    public void registrarChamadaExterna(int andar, Direcao direcao) {
        validarAndar(andar);

        if (direcao == null) {
            throw new IllegalArgumentException(
                    "A direção não pode ser nula.");
        }

        if (direcao != Direcao.SUBINDO &&
                direcao != Direcao.DESCENDO) {
            throw new IllegalArgumentException(
                    "A chamada externa deve indicar SUBINDO ou DESCENDO.");
        }

        if (andar == elevador.getAndarMinimo()
                && direcao == Direcao.DESCENDO) {
            throw new IllegalArgumentException(
                    "Não existe pavimento abaixo do térreo.");
        }

        if (andar == elevador.getAndarMaximo()
                && direcao == Direcao.SUBINDO) {
            throw new IllegalArgumentException(
                    "Não existe pavimento acima do último andar.");
        }

        elevador.chamarElevador(andar, direcao);
    }

    @Override
    public void registrarDestinoInterno(int andar) {
        solicitarAndar(andar);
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

    private void validarAndar(int andar) {
        if (andar < elevador.getAndarMinimo()
                || andar > elevador.getAndarMaximo()) {
            throw new IllegalArgumentException(
                    "Andar inválido: " + andar);
        }
    }
}
