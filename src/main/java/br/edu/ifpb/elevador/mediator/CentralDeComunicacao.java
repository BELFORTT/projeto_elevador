package br.edu.ifpb.elevador.mediator;

import br.edu.ifpb.elevador.command.AbrirPortaCommand;
import br.edu.ifpb.elevador.command.ChamarElevadorCommand;
import br.edu.ifpb.elevador.command.Comando;
import br.edu.ifpb.elevador.command.FecharPortaCommand;
import br.edu.ifpb.elevador.command.SolicitarAndarCommand;
import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.observer.ObservadorElevador;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CentralDeComunicacao implements MediadorPaineis {
    private final ComandoElevador comandoElevador;
    private final List<PainelSupervisao> supervisores = new ArrayList<>();
    private final List<String> historicoComandos = new ArrayList<>();

    public CentralDeComunicacao(ComandoElevador comandoElevador) {
        this.comandoElevador = Objects.requireNonNull(comandoElevador, "O comando do elevador não pode ser nulo.");
    }

    @Override
    public void registrarSupervisao(PainelSupervisao painel) {
        Objects.requireNonNull(painel, "O painel de supervisão não pode ser nulo.");
        painel.sincronizarEstado();
        if (!supervisores.contains(painel)) {
            supervisores.add(painel);
            comandoElevador.adicionarObservador(painel);
        }
    }

    @Override
    public void enviarDestinoInterno(String origem, int andar) {
        despachar(origem, new SolicitarAndarCommand(comandoElevador, andar));
    }

    @Override
    public void enviarChamadaExterna(String origem, int andar, Direcao direcao) {
        despachar(origem, new ChamarElevadorCommand(comandoElevador, andar, direcao));
    }

    @Override
    public void solicitarAberturaPorta(String origem) {
        despachar(origem, new AbrirPortaCommand(comandoElevador));
    }

    @Override
    public void solicitarFechamentoPorta(String origem) {
        despachar(origem, new FecharPortaCommand(comandoElevador));
    }

    @Override
    public int consultarAndarAtual() {
        return comandoElevador.consultarAndarAtual();
    }

    @Override
    public String consultarEstado() {
        return comandoElevador.consultarEstado();
    }

    @Override
    public boolean isPortaAberta() {
        return comandoElevador.isPortaAberta();
    }

    @Override
    public List<Requisicao> consultarRequisicoesPendentes() {
        return comandoElevador.consultarRequisicoesPendentes();
    }

    @Override
    public List<String> consultarHistoricoComandos() {
        return List.copyOf(historicoComandos);
    }

    @Override
    public void adicionarObservador(ObservadorElevador observador) {
        comandoElevador.adicionarObservador(observador);
    }

    @Override
    public void removerObservador(ObservadorElevador observador) {
        supervisores.remove(observador);
        comandoElevador.removerObservador(observador);
    }

    private void despachar(String origem, Comando comando) {
        if (origem == null || origem.isBlank()) {
            throw new IllegalArgumentException("A origem do comando é obrigatória.");
        }
        boolean portaAntes = comandoElevador.isPortaAberta();
        int pendentesAntes = comandoElevador.consultarRequisicoesPendentes().size();

        comando.executar();

        boolean houveEfeito = comandoElevador.isPortaAberta() != portaAntes
                || comandoElevador.consultarRequisicoesPendentes().size() != pendentesAntes;
        if (!houveEfeito) {
            return;
        }

        String registro = origem.trim() + " -> " + comando.descrever();
        historicoComandos.add(registro);
        for (PainelSupervisao supervisor : List.copyOf(supervisores)) {
            supervisor.registrarAviso(registro);
        }
    }
}
