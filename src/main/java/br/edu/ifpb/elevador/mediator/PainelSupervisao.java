package br.edu.ifpb.elevador.mediator;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Requisicao;
import br.edu.ifpb.elevador.observer.EventoElevador;
import br.edu.ifpb.elevador.observer.ObservadorElevador;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PainelSupervisao implements ObservadorElevador {
    private static final String ORIGEM = "Supervisao";
    private final MediadorPaineis mediador;
    private final List<String> avisos = new ArrayList<>();
    private int andarAtual;
    private String estadoAtual;
    private boolean portaAberta;

    public PainelSupervisao(MediadorPaineis mediador) {
        this.mediador = Objects.requireNonNull(mediador, "O mediador não pode ser nulo.");
        sincronizarEstado();
    }

    public int consultarAndarAtual() {
        return andarAtual;
    }

    public String consultarEstado() {
        return estadoAtual;
    }

    public boolean isPortaAberta() {
        return portaAberta;
    }

    public List<Requisicao> consultarRequisicoesPendentes() {
        return mediador.consultarRequisicoesPendentes();
    }

    public List<String> consultarAvisos() {
        return List.copyOf(avisos);
    }

    public void registrarDestinoInterno(int andar) {
        mediador.enviarDestinoInterno(ORIGEM, andar);
    }

    public void registrarChamadaExterna(int andar, Direcao direcao) {
        mediador.enviarChamadaExterna(ORIGEM, andar, direcao);
    }

    public void abrirPorta() {
        mediador.solicitarAberturaPorta(ORIGEM);
    }

    public void fecharPorta() {
        mediador.solicitarFechamentoPorta(ORIGEM);
    }

    void sincronizarEstado() {
        this.andarAtual = mediador.consultarAndarAtual();
        this.estadoAtual = mediador.consultarEstado();
        this.portaAberta = mediador.isPortaAberta();
    }

    void registrarAviso(String aviso) {
        avisos.add(aviso);
    }

    @Override
    public void atualizar(EventoElevador evento) {
        if (evento == null) {
            return;
        }
        this.andarAtual = evento.andar();
        this.estadoAtual = evento.estado();
        this.portaAberta = evento.portaAberta();
    }
}
