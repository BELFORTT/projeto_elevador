package br.edu.ifpb.elevador.state;

import br.edu.ifpb.elevador.exception.OperacaoPortaException;
import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.observer.TipoEvento;
import br.edu.ifpb.elevador.strategy.AlvoDeslocamento;

public class EstadoDescendo implements EstadoElevador {

    @Override
    public Sentido getSentido() {
        return Sentido.DESCENDO;
    }

    @Override
    public String getNome() {
        return "DESCENDO";
    }

    @Override
    public void abrirPorta(AcoesInternasElevador acoes) {
        throw new OperacaoPortaException("Nao e permitido abrir a porta enquanto o elevador esta descendo.");
    }

    @Override
    public void fecharPorta(AcoesInternasElevador acoes) {
        // porta ja permanece fechada durante o deslocamento
    }

    @Override
    public void executarPasso(AcoesInternasElevador acoes, AlvoDeslocamento alvo) {
        int atual = acoes.getPavimentoAtual();
        int destino = alvo.getPavimento();

        if (destino > atual) {
            EstadoElevador subindo = new EstadoSubindo();
            acoes.registrarUltimoSentido(Sentido.SUBINDO);
            acoes.alterarEstado(subindo);
            subindo.executarPasso(acoes, alvo);
            return;
        }

        if (destino < atual) {
            acoes.deslocar(-1);
        }

        if (acoes.getPavimentoAtual() == destino) {
            if (alvo.ehApenasInversao()) {
                Sentido invertido = alvo.getSentidoAposChegada();
                acoes.registrarInversaoEmExtremo(invertido);
                acoes.alterarEstado(invertido == Sentido.SUBINDO ? new EstadoSubindo() : new EstadoParado());
                return;
            }
            acoes.registrarUltimoSentido(alvo.getSentidoAposChegada());
            acoes.alterarEstado(new EstadoParado());
            acoes.abrirPortaSeFechada();
            acoes.concluirAtendimentoNoPavimentoAtual();
            return;
        }

        acoes.publicar(TipoEvento.EM_DESLOCAMENTO, "Passando pelo pavimento " + acoes.getPavimentoAtual());
    }
}
