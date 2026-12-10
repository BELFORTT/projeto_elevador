package br.edu.ifpb.elevador.mediator;

import br.edu.ifpb.elevador.model.Direcao;
import java.util.Objects;

public class CentralDeComunicacao {

    private final ComandoElevador comandoElevador;

    public CentralDeComunicacao(ComandoElevador comandoElevador) {
        this.comandoElevador = Objects.requireNonNull(
                comandoElevador,
                "O comando do elevador não pode ser nulo."
        );
    }

    public void chamarElevador(int andar, Direcao direcao) {

        if (direcao == null ||
                (direcao != Direcao.SUBINDO &&
                 direcao != Direcao.DESCENDO)) {
            throw new IllegalArgumentException(
                    "A chamada externa deve ser SUBINDO ou DESCENDO."
            );
        }

        comandoElevador.registrarChamadaExterna(andar, direcao);
    }

    public void selecionarAndar(int andar) {
        comandoElevador.registrarDestinoInterno(andar);
    }

    public int consultarAndarAtual() {
        return comandoElevador.consultarAndarAtual();
    }

    public String consultarEstado() {
        return comandoElevador.consultarEstado();
    }
}
