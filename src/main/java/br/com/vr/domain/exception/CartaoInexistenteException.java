package br.com.vr.domain.exception;


import org.springframework.http.HttpStatus;

/**
 * Exceção lançada quando o cartão informado não existe no sistema.
 */
public class CartaoInexistenteException extends RuntimeException {

    public CartaoInexistenteException() {
        super();
    }

    public CartaoInexistenteException(final String message) {
        super(message);
    }

}
