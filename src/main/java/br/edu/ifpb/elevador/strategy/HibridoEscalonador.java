package br.edu.ifpb.elevador.strategy;

import br.edu.ifpb.elevador.exception.EscalonadorException;
import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;
import java.util.Comparator;
import java.util.List;

public class HibridoEscalonador implements Escalonador {

    private final int limiteEsperaStarvation;
    private final Escalonador escalonadorFcfs;
    private final Escalonador escalonadorSstf;

    public HibridoEscalonador(int limiteEsperaStarvation) {
        if (limiteEsperaStarvation <= 0) {
            throw new EscalonadorException("O limite de espera para evitar starvation deve ser maior que zero.");
        }
        this.limiteEsperaStarvation = limiteEsperaStarvation;
        this.escalonadorFcfs = new FCFSEscalonador();
        this.escalonadorSstf = new SSTFEscalonador();
    }

    @Override
    public Requisicao selecionarProximaRequisicao(
            int andarAtual,
            Direcao direcaoAtual,
            int pavimentoMinimo,
            int pavimentoMaximo,
            List<Requisicao> requisicoesPendentes
    ) {
        if (requisicoesPendentes == null) {
            throw new EscalonadorException("A lista de requisições pendentes não pode ser nula.");
        }
        if (pavimentoMinimo > pavimentoMaximo || andarAtual < pavimentoMinimo || andarAtual > pavimentoMaximo) {
            throw new EscalonadorException("Configuração de pavimentos ou andar atual inválida.");
        }
        if (requisicoesPendentes.isEmpty()) {
            return null;
        }

        // 1. Prioridade máxima por aging (evita starvation interrompendo o fluxo normal)
        Requisicao emStarvation = requisicoesPendentes.stream()
                .filter(r -> r.getCiclosEspera() >= limiteEsperaStarvation)
                .min(Comparator
                        .comparingInt(Requisicao::getCiclosEspera).reversed()
                        .thenComparingLong(Requisicao::getOrdemChegada))
                .orElse(null);

        if (emStarvation != null) {
            return emStarvation;
        }

        // 2. Continuidade no sentido atual no estilo LOOK (até o maior/menor andar solicitado)
        if (direcaoAtual == Direcao.SUBINDO) {
            List<Requisicao> candidatasSubida = requisicoesPendentes.stream()
                    .filter(r -> r.getAndar() > andarAtual)
                    .filter(r -> r.isOrigemInterna() || r.getDirecaoDesejada() != Direcao.DESCENDO)
                    .sorted(Comparator
                            .comparingInt(Requisicao::getAndar)
                            .thenComparingLong(Requisicao::getOrdemChegada))
                    .toList();

            if (!candidatasSubida.isEmpty()) {
                return candidatasSubida.get(0);
            }
            // Sem chamadas acima: não vai até o extremo 9 à toa; avalia mais próxima via SSTF
            return escalonadorSstf.selecionarProximaRequisicao(
                    andarAtual, Direcao.DESCENDO, pavimentoMinimo, pavimentoMaximo, requisicoesPendentes
            );
        }

        if (direcaoAtual == Direcao.DESCENDO) {
            List<Requisicao> candidatasDescida = requisicoesPendentes.stream()
                    .filter(r -> r.getAndar() < andarAtual)
                    .filter(r -> r.isOrigemInterna() || r.getDirecaoDesejada() != Direcao.SUBINDO)
                    .sorted(Comparator
                            .comparingInt((Requisicao r) -> Math.abs(r.getAndar() - andarAtual))
                            .thenComparingLong(Requisicao::getOrdemChegada))
                    .toList();

            if (!candidatasDescida.isEmpty()) {
                return candidatasDescida.get(0);
            }
            // Sem chamadas abaixo: avalia mais próxima via SSTF
            return escalonadorSstf.selecionarProximaRequisicao(
                    andarAtual, Direcao.SUBINDO, pavimentoMinimo, pavimentoMaximo, requisicoesPendentes
            );
        }

        // 3. Caso parado/sem direção definida, usa FCFS ou SSTF conforme política base
        return escalonadorFcfs.selecionarProximaRequisicao(
                andarAtual, direcaoAtual, pavimentoMinimo, pavimentoMaximo, requisicoesPendentes
        );
    }
}