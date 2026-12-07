package br.edu.ifpb.elevador.memento;

import br.edu.ifpb.elevador.exception.CentralException;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

public class CofreOperacao {

    private final Deque<RegistroEstado> pilha = new ArrayDeque<>();

    public void guardar(RegistroEstado registro) {
        if (registro == null) {
            throw new CentralException("Nao e possivel guardar um registro nulo.");
        }
        pilha.push(registro);
    }

    public RegistroEstado retirarUltimo() {
        if (pilha.isEmpty()) {
            throw new CentralException("Nao existe registro de estado salvo para restaurar.");
        }
        return pilha.pop();
    }

    public Optional<RegistroEstado> verUltimo() {
        return Optional.ofNullable(pilha.peek());
    }

    public boolean estaVazio() {
        return pilha.isEmpty();
    }

    public int quantidade() {
        return pilha.size();
    }

    // TODO (parte 2): integrar o cofre com o EstadoEmergencia para pausar e retomar automaticamente
}
