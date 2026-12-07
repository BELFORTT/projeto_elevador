package br.edu.ifpb.elevador.command;

import br.edu.ifpb.elevador.core.CentralElevador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BotoeiraCabina {

    private final CentralElevador central;
    private final List<String> historicoAcionamentos = new ArrayList<>();

    public BotoeiraCabina(CentralElevador central) {
        this.central = central;
    }

    public void apertarAndar(int pavimento) {
        disparar(new ComandoSolicitarAndar(central, pavimento));
    }

    public void apertarAbrirPorta() {
        disparar(new ComandoAbrirPorta(central));
    }

    public void apertarFecharPorta() {
        disparar(new ComandoFecharPorta(central));
    }

    public void disparar(ComandoElevador comando) {
        comando.executar();
        historicoAcionamentos.add(comando.descrever());
    }

    public List<String> getHistoricoAcionamentos() {
        return Collections.unmodifiableList(historicoAcionamentos);
    }
}
