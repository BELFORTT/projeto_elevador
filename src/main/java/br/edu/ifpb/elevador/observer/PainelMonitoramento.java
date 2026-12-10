package br.edu.ifpb.elevador.observer;

public class PainelMonitoramento implements ObservadorElevador {

    @Override
    public void atualizar(int andarAtual, String estadoAtual) {
        System.out.printf(
                "[MONITORAMENTO] Andar: %d | Estado: %s%n",
                andarAtual,
                estadoAtual
        );
    }
}
