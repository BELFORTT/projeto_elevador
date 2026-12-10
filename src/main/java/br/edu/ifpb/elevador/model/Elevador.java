package br.edu.ifpb.elevador.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.ifpb.elevador.observer.ObservadorElevador;
import br.edu.ifpb.elevador.state.EstadoElevador;
import br.edu.ifpb.elevador.state.EstadoParado;

public class Elevador {

    private final int andarMinimo;
    private final int andarMaximo;
    private int andarAtual;

    private final Porta porta;
    private EstadoElevador estado;

    private final List<Requisicao> requisicoesPendentes;
    private final List<ObservadorElevador> observadores;

    private long proximaOrdemChegada;

    public Elevador(int quantidadePavimentos, int andarInicial) {

        if (quantidadePavimentos < 1) {
            throw new IllegalArgumentException(
                    "A quantidade de pavimentos deve ser positiva.");
        }

        if (andarInicial < 0 || andarInicial >= quantidadePavimentos) {
            throw new IllegalArgumentException(
                    "Andar inicial inválido.");
        }

        this.andarMinimo = 0;
        this.andarMaximo = quantidadePavimentos - 1;
        this.andarAtual = andarInicial;

        this.porta = new Porta();
        this.porta.abrir();

        this.requisicoesPendentes = new ArrayList<>();
        this.observadores = new ArrayList<>();

        this.proximaOrdemChegada = 1;

        this.estado = new EstadoParado(this);
    }

    public int getAndarAtual() {
        return andarAtual;
    }

    public int getAndarMinimo() {
        return andarMinimo;
    }

    public int getAndarMaximo() {
        return andarMaximo;
    }

    public boolean isPortaAberta() {
        return porta.isAberta();
    }

    public EstadoElevador getEstado() {
        return estado;
    }

    public List<Requisicao> getRequisicoesPendentes() {
        return Collections.unmodifiableList(requisicoesPendentes);
    }

    public void setAndarAtual(int andar) {
        validarAndar(andar);

        if (this.andarAtual == andar) {
            return;
        }

        this.andarAtual = andar;
        notificarObservadores();
    }

    public void setEstado(EstadoElevador estado) {

        if (estado == null) {
            throw new IllegalArgumentException(
                    "O estado não pode ser nulo.");
        }

        String estadoAnterior = this.estado.getDescricao();
        String novoEstado = estado.getDescricao();

        this.estado = estado;

        if (!estadoAnterior.equals(novoEstado)) {
            notificarObservadores();
        }
    }

    public void solicitarAndar(int andar) {
        estado.solicitarAndar(andar);
    }

    public void chamarElevador(int andar, Direcao direcao) {
        estado.chamarElevador(andar, direcao);
    }

    public void abrirPorta() {
        estado.abrirPorta();
    }

    public void fecharPorta() {
        estado.fecharPorta();
    }

    public void abrirPortaFisicamente() {
        porta.abrir();
    }

    public void fecharPortaFisicamente() {
        porta.fechar();
    }

    public void registrarRequisicaoInterna(int andar) {
        validarAndar(andar);

        Requisicao requisicao = new Requisicao(
                andar,
                Direcao.NENHUMA,
                true,
                proximaOrdemChegada++);

        adicionarRequisicao(requisicao);
    }

    public void registrarRequisicaoExterna(int andar, Direcao direcao) {
        validarAndar(andar);

        if (direcao == null ||
                (direcao != Direcao.SUBINDO &&
                        direcao != Direcao.DESCENDO)) {

            throw new IllegalArgumentException(
                    "A direção da chamada externa deve ser SUBINDO ou DESCENDO.");
        }

        Requisicao requisicao = new Requisicao(
                andar,
                direcao,
                false,
                proximaOrdemChegada++);

        adicionarRequisicao(requisicao);
    }

    public void adicionarRequisicao(Requisicao requisicao) {

        if (requisicao == null) {
            throw new IllegalArgumentException(
                    "A requisição não pode ser nula.");
        }

        validarAndar(requisicao.getAndar());

        requisicoesPendentes.add(requisicao);
    }

    public void removerRequisicao(Requisicao requisicao) {
        requisicoesPendentes.remove(requisicao);
    }

    public void adicionarObservador(ObservadorElevador observador) {

        if (observador == null) {
            throw new IllegalArgumentException(
                    "O observador não pode ser nulo.");
        }

        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void removerObservador(ObservadorElevador observador) {
        observadores.remove(observador);
    }

    private void notificarObservadores() {

        String descricaoEstado = estado.getDescricao();

        for (ObservadorElevador observador : observadores) {
            observador.atualizar(andarAtual, descricaoEstado);
        }
    }

    private void validarAndar(int andar) {

        if (andar < andarMinimo || andar > andarMaximo) {
            throw new IllegalArgumentException(
                    "Andar inválido: " + andar);
        }
    }
}
