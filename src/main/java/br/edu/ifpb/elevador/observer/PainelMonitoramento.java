package br.edu.ifpb.elevador.observer;

import java.util.ArrayList;
import java.util.List;

public class PainelMonitoramento implements ObservadorElevador {
    private final List<EventoElevador> eventos = new ArrayList<>();

    @Override
    public void atualizar(EventoElevador evento) {
        if (evento != null) {
            eventos.add(evento);
        }
    }

    public List<EventoElevador> getEventos() {
        return List.copyOf(eventos);
    }

    public void limpar() {
        eventos.clear();
    }
}
