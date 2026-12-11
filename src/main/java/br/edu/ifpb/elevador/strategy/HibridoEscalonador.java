package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.exception.EscalonadorException;
import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class HibridoEscalonador implements Escalonador {
    private final int limiteEsperaStarvation;
    private final Escalonador escalonadorBase;
    private final Escalonador escalonadorProximidade;

    public HibridoEscalonador(int limiteEsperaStarvation) {
        this(limiteEsperaStarvation, new FCFSEscalonador(), new SSTFEscalonador());
    }

    public HibridoEscalonador(
            int limiteEsperaStarvation,
            Escalonador escalonadorBase,
            Escalonador escalonadorProximidade) {
        if (limiteEsperaStarvation <= 0) {
            throw new EscalonadorException("O limite de espera deve ser maior que zero.");
        }
        this.limiteEsperaStarvation = limiteEsperaStarvation;
        this.escalonadorBase = Objects.requireNonNull(escalonadorBase, "Escalonador base obrigatório.");
        this.escalonadorProximidade = Objects.requireNonNull(escalonadorProximidade, "Escalonador de proximidade obrigatório.");
    }

    @Override
    public Requisicao selecionarProximaRequisicao(
            int andarAtual,
            Direcao direcaoAtual,
            int pavimentoMinimo,
            int pavimentoMaximo,
            List<Requisicao> requisicoesPendentes) {
        ValidacaoEscalonador.validar(andarAtual, pavimentoMinimo, pavimentoMaximo, requisicoesPendentes);

        if (requisicoesPendentes.isEmpty()) {
            return null;
        }

        Requisicao prioritaria = requisicoesPendentes.stream()
                .filter(r -> r.getCiclosEspera() >= limiteEsperaStarvation)
                .min(Comparator
                        .comparingInt(Requisicao::getCiclosEspera).reversed()
                        .thenComparingLong(Requisicao::getOrdemChegada))
                .orElse(null);

        if (prioritaria != null) {
            return prioritaria;
        }

        if (direcaoAtual == Direcao.SUBINDO) {
            Requisicao naSubida = requisicoesPendentes.stream()
                    .filter(r -> r.getAndar() >= andarAtual)
                    .filter(r -> r.isOrigemInterna() || r.getDirecaoDesejada() != Direcao.DESCENDO)
                    .min(Comparator
                            .comparingInt(Requisicao::getAndar)
                            .thenComparingLong(Requisicao::getOrdemChegada))
                    .orElse(null);
            if (naSubida != null) {
                return naSubida;
            }
            Requisicao proxima = escalonadorProximidade.selecionarProximaRequisicao(
                    andarAtual, Direcao.DESCENDO, pavimentoMinimo, pavimentoMaximo, requisicoesPendentes);
            if (proxima != null && proxima.getAndar() >= andarAtual) {
                return requisicoesPendentes.stream()
                        .filter(r -> r.getAndar() >= andarAtual)
                        .min(Comparator
                                .comparingInt(Requisicao::getAndar).reversed()
                                .thenComparingLong(Requisicao::getOrdemChegada))
                        .orElse(proxima);
            }
            return proxima;
        }

        if (direcaoAtual == Direcao.DESCENDO) {
            Requisicao naDescida = requisicoesPendentes.stream()
                    .filter(r -> r.getAndar() <= andarAtual)
                    .filter(r -> r.isOrigemInterna() || r.getDirecaoDesejada() != Direcao.SUBINDO)
                    .min(Comparator
                            .comparingInt(Requisicao::getAndar).reversed()
                            .thenComparingLong(Requisicao::getOrdemChegada))
                    .orElse(null);
            if (naDescida != null) {
                return naDescida;
            }
            Requisicao proxima = escalonadorProximidade.selecionarProximaRequisicao(
                    andarAtual, Direcao.SUBINDO, pavimentoMinimo, pavimentoMaximo, requisicoesPendentes);
            if (proxima != null && proxima.getAndar() <= andarAtual) {
                return requisicoesPendentes.stream()
                        .filter(r -> r.getAndar() <= andarAtual)
                        .min(Comparator
                                .comparingInt(Requisicao::getAndar)
                                .thenComparingLong(Requisicao::getOrdemChegada))
                        .orElse(proxima);
            }
            return proxima;
        }

        return escalonadorBase.selecionarProximaRequisicao(
                andarAtual, direcaoAtual, pavimentoMinimo, pavimentoMaximo, requisicoesPendentes);
    }

    @Override
    public boolean consideraDirecaoNaParada() {
        return true;
    }
}
