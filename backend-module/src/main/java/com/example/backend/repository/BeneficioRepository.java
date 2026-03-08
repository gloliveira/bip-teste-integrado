package com.example.backend.repository;

import com.example.backend.entity.Beneficio;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório JPA para a entidade {@link Beneficio}.
 *
 * <p>Extende {@link JpaRepository} para herdar as operações CRUD padrão,
 * e adiciona métodos específicos do domínio.</p>
 */
@Repository
public interface BeneficioRepository extends JpaRepository<Beneficio, Long> {

    /**
     * Busca todos os benefícios com o status ativo especificado.
     *
     * @param ativo true para benefícios ativos, false para inativos
     * @return lista de benefícios com o status informado
     */
    List<Beneficio> findByAtivo(Boolean ativo);

    /**
     * Busca um benefício pelo ID com lock pessimista de escrita.
     * Utilizado na operação de transferência para evitar condições de corrida.
     *
     * @param id ID do benefício
     * @return Optional com o benefício encontrado, ou vazio se não existir
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Beneficio b WHERE b.id = :id")
    Optional<Beneficio> findByIdWithLock(@Param("id") Long id);
}
