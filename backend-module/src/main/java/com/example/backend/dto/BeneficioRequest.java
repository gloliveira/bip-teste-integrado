package com.example.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * DTO de entrada para criação e atualização de Benefícios.
 *
 * <p>Todas as validações de entrada são realizadas aqui via Bean Validation,
 * garantindo que dados inválidos sejam rejeitados antes de chegar à camada
 * de serviço.</p>
 */
@Schema(description = "Dados para criação ou atualização de um Benefício")
public class BeneficioRequest {

    @NotBlank(message = "O nome do benefício é obrigatório.")
    @Size(min = 2, max = 100, message = "O nome deve ter entre 2 e 100 caracteres.")
    @Schema(description = "Nome do benefício", example = "Beneficio A", requiredMode = Schema.RequiredMode.REQUIRED)
    private String nome;

    @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
    @Schema(description = "Descrição detalhada do benefício", example = "Descrição do Beneficio A")
    private String descricao;

    @NotNull(message = "O valor do benefício é obrigatório.")
    @DecimalMin(value = "0.00", inclusive = true, message = "O valor não pode ser negativo.")
    @Digits(integer = 13, fraction = 2, message = "O valor deve ter no máximo 13 dígitos inteiros e 2 decimais.")
    @Schema(description = "Valor monetário do benefício", example = "1000.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal valor;

    @NotNull(message = "O campo 'ativo' é obrigatório.")
    @Schema(description = "Indica se o benefício está ativo", example = "true", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean ativo;


    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }
}
