package br.edu.ifpb.elevador.state;

import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.strategy.AlvoDeslocamento;

public interface EstadoElevador {

    Sentido getSentido();

    String getNome();

    void abrirPorta(AcoesInternasElevador acoes);

    void fecharPorta(AcoesInternasElevador acoes);

    void executarPasso(AcoesInternasElevador acoes, AlvoDeslocamento alvo);
}
