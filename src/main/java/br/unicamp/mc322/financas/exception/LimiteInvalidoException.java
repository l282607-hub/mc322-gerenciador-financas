package br.unicamp.mc322.financas.exception;

public class LimiteInvalidoException extends RuntimeException {
    public LimiteInvalidoException(String mensagem) {
        super(mensagem);
    }
}
