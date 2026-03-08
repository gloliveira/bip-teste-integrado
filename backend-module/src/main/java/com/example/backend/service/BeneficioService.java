package com.example.backend.service;

import com.example.backend.dto.BeneficioRequest;
import com.example.backend.dto.BeneficioResponse;
import com.example.backend.dto.TransferenciaRequest;

import java.util.List;

/**
 * Contrato de serviço para operações sobre Benefícios.
 *
 * <p>Define as operações CRUD e a transferência de valor,
 * desacoplando o controller da implementação concreta.</p>
 */
public interface BeneficioService {

    /**
     * Lista todos os benefícios cadastrados.
     *
     * @return lista de benefícios (pode ser vazia)
     */
    List<BeneficioResponse> listarTodos();

    /**
     * Lista benefícios filtrados pelo status ativo.
     *
     * @param ativo true para listar apenas ativos, false para inativos
     * @return lista filtrada de benefícios
     */
    List<BeneficioResponse> listarPorStatus(Boolean ativo);

    /**
     * Busca um benefício pelo seu identificador único.
     *
     * @param id identificador do benefício
     * @return dados do benefício encontrado
     * @throws com.example.backend.exception.BeneficioNotFoundException se não encontrado
     */
    BeneficioResponse buscarPorId(Long id);

    /**
     * Cria um novo benefício.
     *
     * @param request dados do benefício a ser criado (validados)
     * @return dados do benefício criado, incluindo o ID gerado
     */
    BeneficioResponse criar(BeneficioRequest request);

    /**
     * Atualiza completamente um benefício existente.
     *
     * @param id      identificador do benefício a atualizar
     * @param request novos dados do benefício (validados)
     * @return dados do benefício atualizado
     * @throws com.example.backend.exception.BeneficioNotFoundException se não encontrado
     */
    BeneficioResponse atualizar(Long id, BeneficioRequest request);

    /**
     * Remove um benefício pelo seu identificador.
     *
     * @param id identificador do benefício a remover
     * @throws com.example.backend.exception.BeneficioNotFoundException se não encontrado
     */
    void deletar(Long id);

    /**
     * Transfere um valor monetário de um benefício para outro.
     *
     * <p>A operação é atômica: ou ambos os saldos são atualizados,
     * ou nenhum é (rollback em caso de erro).</p>
     *
     * @param request dados da transferência (fromId, toId, amount)
     * @throws com.example.backend.exception.BeneficioNotFoundException se algum benefício não existir
     * @throws com.example.backend.exception.SaldoInsuficienteException se o saldo de origem for insuficiente
     * @throws IllegalArgumentException se os IDs forem iguais ou o valor for inválido
     */
    void transferir(TransferenciaRequest request);
}
