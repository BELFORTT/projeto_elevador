package br.edu.ifpb.elevador.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.ifpb.elevador.state.EstadoElevador;
import br.edu.ifpb.elevador.state.EstadoParado;

public class Elevador {
    private final int andarMinimo;
    private final int andarMaximo;
    private int andarAtual;
    private final Porta porta;
    private EstadoElevador estado;
    private final List<Requisicao> requisicoesPendentes;

    public Elevador(int quantidadePavimentos, int andarInicial) {
        if (quantidadePavimentos < 1) {
            throw new IllegalArgumentException(
                    "A quantidade de pavimentos deve ser positiva");
        }

        if (andarInicial < 0 || andarInicial >= quantidadePavimentos) {
            throw new IllegalArgumentException(
                    "Andar inicial inválido");
        }

        this.andarMinimo = 0;
        this.andarMaximo = quantidadePavimentos - 1;
        this.andarAtual = andarInicial;
        this.porta = new Porta();
        this.porta.abrir();
        this.estado = new EstadoParado(this);
        this.requisicoesPendentes = new ArrayList<>();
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

    public Porta getPorta() {
        return porta;
    }

    public EstadoElevador getEstado() {
        return estado;
    }

    public List<Requisicao> getRequisicoesPendentes() {
        return Collections.unmodifiableList(requisicoesPendentes);
    }

    public void setAndarAtual(int andar) {
        if (andar < andarMinimo || andar > andarMaximo) {
            throw new IllegalArgumentException("Andar inválido");
        }

        this.andarAtual = andar;
    }

    public void setEstado(EstadoElevador estado) {
        if (estado == null) {
            throw new IllegalArgumentException(
                    "O estado não pode ser nulo");
        }

        this.estado = estado;
    }

    public void adicionarRequisicao(Requisicao requisicao) {
        if (requisicao == null) {
            throw new IllegalArgumentException(
                    "A requisição não pode ser nula");
        }

        requisicoesPendentes.add(requisicao);
    }

    public void removerRequisicao(Requisicao requisicao) {
        requisicoesPendentes.remove(requisicao);
    }
    
}
