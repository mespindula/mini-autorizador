package br.com.vr.domain.exception;

/**
 * Exceção lançada quando o cartão informado não existe no sistema.
 */
public class CartaoExistenteException extends RuntimeException {
    public CartaoExistenteException(String id) {
        super("Cartão já existente: " + id);
    }
}