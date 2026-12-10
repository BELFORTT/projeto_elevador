package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.service.CentralDeComando;

public class FecharPortaCommand implements Comando {
    private final CentralDeComando central;

    public FecharPortaCommand(CentralDeComando central) {
        if (central == null) {
            throw new IllegalArgumentException("A central não pode ser nula");
        }
        this.central = central;
    }

    @Override 
    public void executar() {
        central.fecharPorta();
    }
}
