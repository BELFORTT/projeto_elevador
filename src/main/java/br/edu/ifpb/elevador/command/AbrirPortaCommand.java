package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.service.CentralDeComando;

public class AbrirPortaCommand implements Comando {
    private final CentralDeComando central;

    public AbrirPortaCommand(CentralDeComando central) {
        if (central == null) {
            throw new IllegalArgumentException("A central de comando não pode ser nula");
        }
        this.central = central;
    }

    @Override 
    public void executar() {
        central.abrirPorta();
    }
}
