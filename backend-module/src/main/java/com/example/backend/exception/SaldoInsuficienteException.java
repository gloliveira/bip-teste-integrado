package com.example.backend.exception;

/**
 * Exceção lançada quando uma transferência não pode ser realizada
 * por falta de saldo no benefício de origem.
 */
public class SaldoInsuficienteException extends RuntimeException {

    public SaldoInsuficienteException(String message) {
        super(message);
    }
}
