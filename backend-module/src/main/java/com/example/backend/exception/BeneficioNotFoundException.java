package com.example.backend.exception;

/**
 * Exceção lançada quando um Benefício não é encontrado pelo ID informado.
 */
public class BeneficioNotFoundException extends RuntimeException {

    private final Long id;

    public BeneficioNotFoundException(Long id) {
        super("Benefício não encontrado com ID: " + id);
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
