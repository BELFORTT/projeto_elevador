package br.edu.ifpb.elevador.strategy;

import java.util.Optional;

public class EscalonamentoScan implements EstrategiaEscalonamento {

    @Override
    public String getNome() {
        return "SCAN";
    }

    @Override
    public Optional<AlvoDeslocamento> escolherProximo(ContextoRota contexto) {
        // TODO (parte 2): implementar algoritmo SCAN (elevador) conforme enunciado:
        // 1. manter sentido atual (se PARADO, iniciar subindo quando houver chamada acima)
        // 2. escolher a chamada mais proxima no sentido atual
        // 3. se nao houver mais chamadas nesse sentido mas houver no oposto,
        //    retornar AlvoDeslocamento.inversao(extremo, sentido.inverter())
        //    (cenario base do PDF: 5 -> 7 -> 8 -> 9 -> 3 -> 1 = 12 pavimentos)
        throw new UnsupportedOperationException("Escalonamento SCAN ainda nao foi implementado.");
    }
}
