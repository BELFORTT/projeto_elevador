package br.edu.ifpb.elevador.factory;

import br.edu.ifpb.elevador.exception.EscalonadorException;
import br.edu.ifpb.elevador.strategy.Escalonador;
import br.edu.ifpb.elevador.strategy.FCFSEscalonador;
import br.edu.ifpb.elevador.strategy.HibridoEscalonador;
import br.edu.ifpb.elevador.strategy.SCANEscalonador;
import br.edu.ifpb.elevador.strategy.SSTFEscalonador;
import java.util.Locale;

public class EscalonadorFactory {

    private static final int LIMITE_PADRAO_STARVATION = 4;

    public Escalonador criarEscalonador(String tipoAlgoritmo) {
        if (tipoAlgoritmo == null || tipoAlgoritmo.isBlank()) {
            throw new EscalonadorException("O tipo de escalonador não pode ser vazio ou nulo.");
        }

        return switch (tipoAlgoritmo.trim().toUpperCase(Locale.ROOT)) {
            case "FCFS" -> new FCFSEscalonador();
            case "SSTF" -> new SSTFEscalonador();
            case "SCAN" -> new SCANEscalonador();
            case "HIBRIDO", "LOOK", "SCAN_LOOK" -> new HibridoEscalonador(LIMITE_PADRAO_STARVATION);
            default -> throw new EscalonadorException("Algoritmo de escalonamento desconhecido: " + tipoAlgoritmo);
        };
    }
}