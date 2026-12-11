package br.edu.ifpb.elevador.model;

import br.edu.ifpb.elevador.observer.EventoElevador;
import br.edu.ifpb.elevador.observer.ObservadorElevador;
import br.edu.ifpb.elevador.state.EstadoDescendo;
import br.edu.ifpb.elevador.state.EstadoElevador;
import br.edu.ifpb.elevador.state.EstadoParado;
import br.edu.ifpb.elevador.state.EstadoSubindo;

import java.util.ArrayList;
import java.util.List;

public class Elevador {
    private final int andarMinimo;
    private final int andarMaximo;
    private int andarAtual;
    private final Porta porta;
    private EstadoElevador estado;
    private final List<Requisicao> requisicoesPendentes;
    private final List<ObservadorElevador> observadores;
    private long proximaOrdemChegada;

    public Elevador(int quantidadePavimentos) {
        this(quantidadePavimentos, 0);
    }

    public Elevador(int quantidadePavimentos, int andarInicial) {
        if (quantidadePavimentos < 1) {
            throw new IllegalArgumentException("A quantidade de pavimentos deve ser positiva.");
        }
        if (andarInicial < 0 || andarInicial >= quantidadePavimentos) {
            throw new IllegalArgumentException("Andar inicial inválido: " + andarInicial);
        }

        this.andarMinimo = 0;
        this.andarMaximo = quantidadePavimentos - 1;
        this.andarAtual = andarInicial;
        this.porta = new Porta();
        this.requisicoesPendentes = new ArrayList<>();
        this.observadores = new ArrayList<>();
        this.proximaOrdemChegada = 1;
        this.estado = new EstadoParado(this, this.porta);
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
        return List.copyOf(requisicoesPendentes);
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

    public void iniciarSubida() {
        estado.iniciarSubida();
    }

    public void iniciarDescida() {
        estado.iniciarDescida();
    }

    public void mover() {
        estado.mover();
    }

    public void parar(boolean abrirPorta) {
        estado.parar(abrirPorta);
    }

    public void avancarUmAndar() {
        if (!(estado instanceof EstadoSubindo)) {
            throw new IllegalStateException("O elevador não está em estado de subida.");
        }
        garantirPortaFechada();
        validarAndar(andarAtual + 1);
        andarAtual++;
        notificar("Em deslocamento");
    }

    public void recuarUmAndar() {
        if (!(estado instanceof EstadoDescendo)) {
            throw new IllegalStateException("O elevador não está em estado de descida.");
        }
        garantirPortaFechada();
        validarAndar(andarAtual - 1);
        andarAtual--;
        notificar("Em deslocamento");
    }

    public void alterarEstado(EstadoElevador novoEstado, String detalhe) {
        if (novoEstado == null) {
            throw new IllegalArgumentException("O estado não pode ser nulo.");
        }
        if (!(novoEstado instanceof EstadoParado) && porta.isAberta()) {
            throw new IllegalStateException("A porta deve estar fechada antes do deslocamento.");
        }
        this.estado = novoEstado;
        notificar(detalhe);
    }

    public void registrarRequisicaoInterna(int andar) {
        validarAndar(andar);
        adicionarRequisicao(new Requisicao(andar, Direcao.NENHUMA, true, proximaOrdemChegada++));
    }

    public void registrarRequisicaoExterna(int andar, Direcao direcao) {
        validarChamadaExterna(andar, direcao);
        adicionarRequisicao(new Requisicao(andar, direcao, false, proximaOrdemChegada++));
    }

    public void adicionarRequisicao(Requisicao requisicao) {
        if (requisicao == null) {
            throw new IllegalArgumentException("A requisição não pode ser nula.");
        }
        if (requisicao.isOrigemInterna()) {
            validarAndar(requisicao.getAndar());
            if (requisicao.getDirecaoDesejada() != Direcao.NENHUMA) {
                throw new IllegalArgumentException("Requisição interna deve usar direção NENHUMA.");
            }
        } else {
            validarChamadaExterna(requisicao.getAndar(), requisicao.getDirecaoDesejada());
        }

        if (requisicoesPendentes.stream().anyMatch(r -> r.mesmaSolicitacao(requisicao))) {
            return;
        }
        if (requisicao.getOrdemChegada() >= proximaOrdemChegada) {
            proximaOrdemChegada = requisicao.getOrdemChegada() + 1;
        }
        requisicoesPendentes.add(requisicao);
    }

    public List<Requisicao> atenderRequisicoes(Requisicao alvo, Direcao direcaoMovimento, boolean filtrarDirecao) {
        if (filtrarDirecao && alvo == null) {
            throw new IllegalArgumentException("A requisição alvo não pode ser nula.");
        }
        Direcao sentido = (alvo != null && !alvo.isOrigemInterna())
                ? alvo.getDirecaoDesejada()
                : (direcaoMovimento != null ? direcaoMovimento : Direcao.NENHUMA);

        List<Requisicao> atendidas = requisicoesPendentes.stream()
                .filter(r -> r.getAndar() == andarAtual)
                .filter(r -> !filtrarDirecao
                        || r.equals(alvo)
                        || r.isOrigemInterna()
                        || (sentido != Direcao.NENHUMA && r.getDirecaoDesejada() == sentido))
                .toList();

        requisicoesPendentes.removeAll(atendidas);
        return atendidas;
    }

    public void envelhecerRequisicoes() {
        for (Requisicao requisicao : requisicoesPendentes) {
            requisicao.incrementarEspera();
        }
    }

    public void adicionarObservador(ObservadorElevador observador) {
        if (observador == null) {
            throw new IllegalArgumentException("O observador não pode ser nulo.");
        }
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void removerObservador(ObservadorElevador observador) {
        observadores.remove(observador);
    }

    public void notificar(String detalhe) {
        EventoElevador evento = new EventoElevador(
                andarAtual,
                estado.getDescricao(),
                porta.isAberta(),
                List.copyOf(requisicoesPendentes),
                detalhe
        );
        for (ObservadorElevador observador : List.copyOf(observadores)) {
            observador.atualizar(evento);
        }
    }

    private void garantirPortaFechada() {
        if (porta.isAberta()) {
            throw new IllegalStateException("Não é possível mover o elevador com a porta aberta.");
        }
    }

    private void validarChamadaExterna(int andar, Direcao direcao) {
        validarAndar(andar);
        if (direcao != Direcao.SUBINDO && direcao != Direcao.DESCENDO) {
            throw new IllegalArgumentException("A chamada externa deve indicar SUBINDO ou DESCENDO.");
        }
        if (andar == andarMinimo && direcao == Direcao.DESCENDO) {
            throw new IllegalArgumentException("Não existe pavimento abaixo do térreo.");
        }
        if (andar == andarMaximo && direcao == Direcao.SUBINDO) {
            throw new IllegalArgumentException("Não existe pavimento acima do último andar.");
        }
    }

    private void validarAndar(int andar) {
        if (andar < andarMinimo || andar > andarMaximo) {
            throw new IllegalArgumentException("Andar inválido: " + andar);
        }
    }
}
