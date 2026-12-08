package br.edu.ifpb.elevador.state;

import br.edu.ifpb.elevador.model.Sentido;
import br.edu.ifpb.elevador.observer.TipoEvento;

// contrato interno usado apenas pelos estados para mexer na central sem expor setters publicos
public interface AcoesInternasElevador {

    int getPavimentoAtual();

    void alterarEstado(EstadoElevador novoEstado);

    void registrarUltimoSentido(Sentido sentido);

    void abrirPortaSeFechada();

    void fecharPortaSeAberta();

    void deslocar(int delta);

    void concluirAtendimentoNoPavimentoAtual();

    void registrarInversaoEmExtremo(Sentido proximoSentido);

    void publicar(TipoEvento tipo, String detalhe);
}
