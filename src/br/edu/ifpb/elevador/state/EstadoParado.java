package br.edu.ifpb.elevador.state;

import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.strategy.AlvoDeslocamento;

public class EstadoParado implements EstadoElevador {

    @Override
    public Sentido getSentido() {
        return Sentido.PARADO;
    }

    @Override
    public String getNome() {
        return "PARADO";
    }

    @Override
    public void abrirPorta(AcoesInternasElevador acoes) {
        acoes.abrirPortaSeFechada();
    }

    @Override
    public void fecharPorta(AcoesInternasElevador acoes) {
        acoes.fecharPortaSeAberta();
    }

    @Override
    public void executarPasso(AcoesInternasElevador acoes, AlvoDeslocamento alvo) {
        int atual = acoes.getPavimentoAtual();
        int destino = alvo.getPavimento();

        if (destino == atual) {
            if (alvo.ehApenasInversao()) {
                acoes.registrarInversaoEmExtremo(alvo.getSentidoAposChegada());
                return;
            }
            acoes.abrirPortaSeFechada();
            acoes.concluirAtendimentoNoPavimentoAtual();
            return;
        }

        // fecha automaticamente antes de iniciar subida ou descida
        acoes.fecharPortaSeAberta();

        EstadoElevador proximoEstado;
        if (destino > atual) {
            acoes.registrarUltimoSentido(Sentido.SUBINDO);
            proximoEstado = new EstadoSubindo();
        } else {
            acoes.registrarUltimoSentido(Sentido.DESCENDO);
            proximoEstado = new EstadoDescendo();
        }

        acoes.alterarEstado(proximoEstado);
        proximoEstado.executarPasso(acoes, alvo);
    }
}
