package com.example.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * DTO de entrada para a operação de transferência de valor entre benefícios.
 */
@Schema(description = "Dados para transferência de valor entre dois Benefícios")
public class TransferenciaRequest {

    @NotNull(message = "O ID do benefício de origem é obrigatório.")
    @Positive(message = "O ID do benefício de origem deve ser um número positivo.")
    @Schema(description = "ID do benefício de origem", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long fromId;

    @NotNull(message = "O ID do benefício de destino é obrigatório.")
    @Positive(message = "O ID do benefício de destino deve ser um número positivo.")
    @Schema(description = "ID do benefício de destino", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long toId;

    @NotNull(message = "O valor da transferência é obrigatório.")
    @DecimalMin(value = "0.01", message = "O valor da transferência deve ser maior que zero.")
    @Digits(integer = 13, fraction = 2, message = "O valor deve ter no máximo 13 dígitos inteiros e 2 decimais.")
    @Schema(description = "Valor a ser transferido", example = "200.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal amount;


    public Long getFromId() {
        return fromId;
    }

    public void setFromId(Long fromId) {
        this.fromId = fromId;
    }

    public Long getToId() {
        return toId;
    }

    public void setToId(Long toId) {
        this.toId = toId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
