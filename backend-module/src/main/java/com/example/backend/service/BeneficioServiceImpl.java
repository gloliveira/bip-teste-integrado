package com.example.backend.service;

import com.example.backend.dto.BeneficioRequest;
import com.example.backend.dto.BeneficioResponse;
import com.example.backend.dto.TransferenciaRequest;
import com.example.backend.entity.Beneficio;
import com.example.backend.exception.BeneficioNotFoundException;
import com.example.backend.exception.SaldoInsuficienteException;
import com.example.backend.repository.BeneficioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementação concreta de {@link BeneficioService}.
 *
 * <p>Aplica as regras de negócio para CRUD e transferência de benefícios,
 * com controle transacional adequado para garantir consistência dos dados.</p>
 *
 * <p><strong>Decisões de design:</strong></p>
 * <ul>
 *   <li>Todas as operações de escrita são marcadas com {@code @Transactional}
 *       para garantir atomicidade e rollback automático em caso de erro.</li>
 *   <li>A transferência usa lock pessimista via repositório para evitar
 *       condições de corrida em ambientes de alta concorrência.</li>
 *   <li>A ordenação de lock pelo menor ID previne deadlocks.</li>
 *   <li>Todas as validações de negócio são realizadas antes de qualquer
 *       modificação no banco de dados.</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class BeneficioServiceImpl implements BeneficioService {

    private final BeneficioRepository beneficioRepository;

    public BeneficioServiceImpl(BeneficioRepository beneficioRepository) {
        this.beneficioRepository = beneficioRepository;
    }

    // -------------------------------------------------------------------------
    // Operações de leitura
    // -------------------------------------------------------------------------

    @Override
    public List<BeneficioResponse> listarTodos() {
        return beneficioRepository.findAll()
                .stream()
                .map(BeneficioResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public List<BeneficioResponse> listarPorStatus(Boolean ativo) {
        return beneficioRepository.findByAtivo(ativo)
                .stream()
                .map(BeneficioResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public BeneficioResponse buscarPorId(Long id) {
        Beneficio beneficio = encontrarOuLancarExcecao(id);
        return BeneficioResponse.from(beneficio);
    }

    // -------------------------------------------------------------------------
    // Operações de escrita
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public BeneficioResponse criar(BeneficioRequest request) {
        Beneficio beneficio = new Beneficio();
        preencherDados(beneficio, request);
        Beneficio salvo = beneficioRepository.save(beneficio);
        return BeneficioResponse.from(salvo);
    }

    @Override
    @Transactional
    public BeneficioResponse atualizar(Long id, BeneficioRequest request) {
        Beneficio beneficio = encontrarOuLancarExcecao(id);
        preencherDados(beneficio, request);
        Beneficio atualizado = beneficioRepository.save(beneficio);
        return BeneficioResponse.from(atualizado);
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        Beneficio beneficio = encontrarOuLancarExcecao(id);
        beneficioRepository.delete(beneficio);
    }

    @Override
    @Transactional
    public void transferir(TransferenciaRequest request) {
        Long fromId = request.getFromId();
        Long toId   = request.getToId();
        BigDecimal amount = request.getAmount();

        // Validação de negócio: IDs distintos
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException(
                    "O benefício de origem e de destino não podem ser o mesmo.");
        }

        // Adquire locks na ordem crescente de ID para prevenir deadlocks
        Long firstLockId  = fromId < toId ? fromId : toId;
        Long secondLockId = fromId < toId ? toId   : fromId;

        Beneficio first = beneficioRepository.findByIdWithLock(firstLockId)
                .orElseThrow(() -> new BeneficioNotFoundException(firstLockId));
        Beneficio second = beneficioRepository.findByIdWithLock(secondLockId)
                .orElseThrow(() -> new BeneficioNotFoundException(secondLockId));

        // Reidentifica origem e destino após o lock ordenado
        Beneficio from = fromId.equals(firstLockId) ? first : second;
        Beneficio to   = toId.equals(firstLockId)   ? first : second;

        // Verificação de saldo suficiente
        if (from.getValor().compareTo(amount) < 0) {
            throw new SaldoInsuficienteException(
                    String.format("Saldo insuficiente no benefício '%s' (ID %d). "
                            + "Saldo atual: %.2f, valor solicitado: %.2f.",
                            from.getNome(), from.getId(),
                            from.getValor(), amount));
        }

        // Execução da transferência
        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));

        beneficioRepository.save(from);
        beneficioRepository.save(to);
    }

    // -------------------------------------------------------------------------
    // Métodos auxiliares privados
    // -------------------------------------------------------------------------

    private Beneficio encontrarOuLancarExcecao(Long id) {
        return beneficioRepository.findById(id)
                .orElseThrow(() -> new BeneficioNotFoundException(id));
    }

    private void preencherDados(Beneficio beneficio, BeneficioRequest request) {
        beneficio.setNome(request.getNome().trim());
        beneficio.setDescricao(request.getDescricao() != null
                ? request.getDescricao().trim()
                : null);
        beneficio.setValor(request.getValor());
        beneficio.setAtivo(request.getAtivo());
    }
}
