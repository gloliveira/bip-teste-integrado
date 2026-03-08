package com.example.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO padronizado para respostas de erro da API.
 *
 * <p>Garante que todos os erros retornem uma estrutura consistente,
 * facilitando o tratamento no frontend e em clientes da API.</p>
 */
@Schema(description = "Estrutura padronizada de resposta de erro")
public class ErrorResponse {

    @Schema(description = "Momento em que o erro ocorreu")
    private LocalDateTime timestamp;

    @Schema(description = "Código HTTP do erro", example = "400")
    private int status;

    @Schema(description = "Tipo do erro", example = "Bad Request")
    private String error;

    @Schema(description = "Mensagem descritiva do erro", example = "Dados de entrada inválidos.")
    private String message;

    @Schema(description = "Lista de erros de validação de campos (quando aplicável)")
    private List<FieldError> fieldErrors;


    public ErrorResponse(int status, String error, String message) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.error = error;
        this.message = message;
    }

    public ErrorResponse(int status, String error, String message, List<FieldError> fieldErrors) {
        this(status, error, message);
        this.fieldErrors = fieldErrors;
    }

    // -------------------------------------------------------------------------
    // Classe interna para erros de campo
    // -------------------------------------------------------------------------

    @Schema(description = "Detalhe de erro em um campo específico")
    public static class FieldError {
        @Schema(description = "Nome do campo com erro", example = "nome")
        private String field;

        @Schema(description = "Mensagem de erro do campo", example = "O nome do benefício é obrigatório.")
        private String message;

        public FieldError(String field, String message) {
            this.field = field;
            this.message = message;
        }

        public String getField() {
            return field;
        }

        public String getMessage() {
            return message;
        }
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getStatus() {
        return status;
    }

    public String getError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public List<FieldError> getFieldErrors() {
        return fieldErrors;
    }
}
