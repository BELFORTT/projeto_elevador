package br.edu.ifpb.elevador.strategy;

import java.util.Optional;

public interface EstrategiaEscalonamento {

    String getNome();

    Optional<AlvoDeslocamento> escolherProximo(ContextoRota contexto);
}
