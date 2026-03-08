package com.example.backend.dto;

import com.example.backend.entity.Beneficio;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

/**
 * DTO de saída para representação de Benefícios nas respostas da API.
 *
 * <p>Separa o contrato da API da entidade JPA, evitando exposição de
 * detalhes de implementação como o campo {@code version}.</p>
 */
@Schema(description = "Dados de um Benefício retornados pela API")
public class BeneficioResponse {

    @Schema(description = "Identificador único do benefício", example = "1")
    private Long id;

    @Schema(description = "Nome do benefício", example = "Beneficio A")
    private String nome;

    @Schema(description = "Descrição detalhada do benefício", example = "Descrição do Beneficio A")
    private String descricao;

    @Schema(description = "Valor monetário do benefício", example = "1000.00")
    private BigDecimal valor;

    @Schema(description = "Indica se o benefício está ativo", example = "true")
    private Boolean ativo;

    /**
     * Cria um {@link BeneficioResponse} a partir de uma entidade {@link Beneficio}.
     *
     * @param beneficio entidade de origem (não pode ser nula)
     * @return DTO populado com os dados da entidade
     */
    public static BeneficioResponse from(Beneficio beneficio) {
        BeneficioResponse response = new BeneficioResponse();
        response.id        = beneficio.getId();
        response.nome      = beneficio.getNome();
        response.descricao = beneficio.getDescricao();
        response.valor     = beneficio.getValor();
        response.ativo     = beneficio.getAtivo();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public Boolean getAtivo() {
        return ativo;
    }
}
