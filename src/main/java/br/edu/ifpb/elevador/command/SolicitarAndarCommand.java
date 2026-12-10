package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.service.CentralDeComando;

public class SolicitarAndarCommand implements Comando {
    private final CentralDeComando central;
    private final int andar;

    public SolicitarAndarCommand(CentralDeComando central, int andar) {

        if (central == null) {
            throw new IllegalArgumentException(
                "A central de comando não pode ser nula"
            );
        }
        this.central = central;
        this.andar = andar;
    }

    @Override 
    public void executar() {
        central.solicitarAndar(andar);
    }
}
