package br.edu.ifpb.elevador.state;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.model.Elevador;
import br.edu.ifpb.elevador.model.Porta;

abstract class EstadoBase implements EstadoElevador {
    protected final Elevador elevador;
    protected final Porta porta;

    protected EstadoBase(Elevador elevador, Porta porta) {
        if (elevador == null || porta == null) {
            throw new IllegalArgumentException("Elevador e porta são obrigatórios.");
        }
        this.elevador = elevador;
        this.porta = porta;
    }

    @Override
    public void solicitarAndar(int andar) {
        elevador.registrarRequisicaoInterna(andar);
    }

    @Override
    public void chamarElevador(int andar, Direcao direcao) {
        elevador.registrarRequisicaoExterna(andar, direcao);
    }

    protected void finalizarMovimento(boolean abrirPorta) {
        String detalhe = abrirPorta ? "Chegada ao destino" : "Inversão no extremo";
        if (abrirPorta) {
            porta.abrir();
        }
        elevador.alterarEstado(new EstadoParado(elevador, porta), detalhe);
    }
}
