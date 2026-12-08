package br.edu.ifpb.elevador.exception;

public class ElevadorException extends RuntimeException {

    public ElevadorException(String mensagem) {
        super(mensagem);
    }

    public ElevadorException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
