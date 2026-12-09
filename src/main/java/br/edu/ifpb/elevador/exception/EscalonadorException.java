package br.edu.ifpb.elevador.exception;

public class EscalonadorException extends RuntimeException {
    public EscalonadorException(String mensagem) {
        super(mensagem);
    }

    public EscalonadorException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}