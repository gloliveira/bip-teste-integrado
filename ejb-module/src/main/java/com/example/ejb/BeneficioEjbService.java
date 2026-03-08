package com.example.ejb;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Serviço EJB Stateless responsável pelas operações de negócio sobre Benefícios.
 *
 * <p><strong>Correções aplicadas em relação ao código original:</strong></p>
 * <ul>
 *   <li>Validação de nulidade dos IDs e do valor de transferência.</li>
 *   <li>Validação de que o valor de transferência é positivo (> 0).</li>
 *   <li>Verificação de existência dos benefícios de origem e destino.</li>
 *   <li>Verificação de saldo suficiente antes de realizar o débito.</li>
 *   <li>Uso de {@link LockModeType#PESSIMISTIC_WRITE} para evitar lost-update
 *       em cenários de alta concorrência, garantindo que apenas uma transação
 *       por vez modifique os registros envolvidos.</li>
 *   <li>A anotação {@link TransactionAttribute} com {@link TransactionAttributeType#REQUIRED}
 *       garante que toda a operação ocorra dentro de uma única transação, com
 *       rollback automático em caso de exceção.</li>
 *   <li>O campo {@code VERSION} na entidade {@link Beneficio} fornece uma camada
 *       adicional de optimistic locking para operações fora desta transação.</li>
 * </ul>
 */
@Stateless
public class BeneficioEjbService {

    @PersistenceContext
    private EntityManager em;

    /**
     * Transfere um valor do benefício de origem para o benefício de destino.
     *
     * <p>A operação é executada dentro de uma transação única. Caso qualquer
     * validação falhe ou ocorra erro de concorrência, a transação é revertida
     * automaticamente pelo container EJB.</p>
     *
     * @param fromId ID do benefício de origem (não pode ser nulo)
     * @param toId   ID do benefício de destino (não pode ser nulo)
     * @param amount Valor a transferir (deve ser positivo e não nulo)
     * @throws IllegalArgumentException   se algum parâmetro for inválido
     * @throws SaldoInsuficienteException se o benefício de origem não tiver saldo suficiente
     * @throws jakarta.persistence.EntityNotFoundException se algum dos benefícios não existir
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void transfer(Long fromId, Long toId, BigDecimal amount) {

        // -----------------------------------------------------------------------
        // 1. Validação dos parâmetros de entrada
        // -----------------------------------------------------------------------
        Objects.requireNonNull(fromId, "O ID do benefício de origem não pode ser nulo.");
        Objects.requireNonNull(toId, "O ID do benefício de destino não pode ser nulo.");
        Objects.requireNonNull(amount, "O valor da transferência não pode ser nulo.");

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "O valor da transferência deve ser maior que zero. Valor informado: " + amount);
        }

        if (fromId.equals(toId)) {
            throw new IllegalArgumentException(
                    "O benefício de origem e de destino não podem ser o mesmo.");
        }

        // -----------------------------------------------------------------------
        // 2. Busca com PESSIMISTIC_WRITE para evitar lost-update concorrente.
        //    A ordem de lock é sempre pelo menor ID para prevenir deadlocks.
        // -----------------------------------------------------------------------
        Long firstLockId  = fromId < toId ? fromId : toId;
        Long secondLockId = fromId < toId ? toId   : fromId;

        Beneficio first  = em.find(Beneficio.class, firstLockId,  LockModeType.PESSIMISTIC_WRITE);
        Beneficio second = em.find(Beneficio.class, secondLockId, LockModeType.PESSIMISTIC_WRITE);

        if (first == null) {
            throw new jakarta.persistence.EntityNotFoundException(
                    "Benefício não encontrado com ID: " + firstLockId);
        }
        if (second == null) {
            throw new jakarta.persistence.EntityNotFoundException(
                    "Benefício não encontrado com ID: " + secondLockId);
        }

        // Reidentifica origem e destino após o lock ordenado
        Beneficio from = fromId.equals(firstLockId) ? first : second;
        Beneficio to   = toId.equals(firstLockId)   ? first : second;

        // -----------------------------------------------------------------------
        // 3. Verificação de saldo suficiente
        // -----------------------------------------------------------------------
        if (from.getValor().compareTo(amount) < 0) {
            throw new SaldoInsuficienteException(
                    String.format("Saldo insuficiente no benefício '%s' (ID %d). "
                            + "Saldo atual: %.2f, valor solicitado: %.2f.",
                            from.getNome(), from.getId(),
                            from.getValor(), amount));
        }

        // -----------------------------------------------------------------------
        // 4. Execução da transferência
        // -----------------------------------------------------------------------
        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));

        // O merge é chamado explicitamente para garantir a persistência.
        // O @Version na entidade fornece optimistic locking adicional.
        em.merge(from);
        em.merge(to);
    }
}
