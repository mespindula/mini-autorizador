package br.com.vr.domain.exception;

/**
 * Exceção lançada quando o saldo disponível do cartão é insuficiente para a transação.
 */
public class SaldoInsuficienteException extends RuntimeException {

    public SaldoInsuficienteException() {
        super("SALDO_INSUFICIENTE");
    }
}
