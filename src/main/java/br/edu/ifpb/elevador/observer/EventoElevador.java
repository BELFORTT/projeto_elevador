package br.edu.ifpb.elevador.observer;

import br.edu.ifpb.elevador.model.Requisicao;

import java.util.List;

public record EventoElevador(
        int andar,
        String estado,
        boolean portaAberta,
        List<Requisicao> fila,
        String detalhe
) {
}
