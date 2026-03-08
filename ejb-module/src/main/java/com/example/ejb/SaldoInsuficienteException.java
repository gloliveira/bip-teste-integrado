package com.example.ejb;

/**
 * Exceção lançada quando uma transferência é solicitada mas o benefício
 * de origem não possui saldo suficiente para cobrir o valor solicitado.
 */
public class SaldoInsuficienteException extends RuntimeException {

    public SaldoInsuficienteException(String message) {
        super(message);
    }

    public SaldoInsuficienteException(String message, Throwable cause) {
        super(message, cause);
    }
}
