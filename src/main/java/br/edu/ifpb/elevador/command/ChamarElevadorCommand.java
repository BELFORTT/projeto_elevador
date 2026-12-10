
package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.model.Direcao;
import br.edu.ifpb.elevador.service.CentralDeComando;

public class ChamarElevadorCommand implements Comando {

    private final CentralDeComando central;
    private final int andar;
    private final Direcao direcao;

    public ChamarElevadorCommand(
            CentralDeComando central,
            int andar,
            Direcao direcao) {

        if (central == null) {
            throw new IllegalArgumentException(
                    "A central de comando não pode ser nula");
        }

        if (direcao == null) {
            throw new IllegalArgumentException(
                    "A direção não pode ser nula");
        }

        this.central = central;
        this.andar = andar;
        this.direcao = direcao;
    }

    @Override
    public void executar() {
        central.chamarElevador(andar, direcao);
    }
}
