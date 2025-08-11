package br.com.vr.domain.exception;

/**
 * Exceção lançada quando a senha do cartão não corresponde à senha cadastrada.
 */
public class SenhaInvalidaException extends RuntimeException {

    public SenhaInvalidaException() {
        super("SENHA_INVALIDA");
    }
}
