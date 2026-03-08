package com.example.backend.service;

import com.example.backend.dto.BeneficioRequest;
import com.example.backend.dto.BeneficioResponse;
import com.example.backend.dto.TransferenciaRequest;
import com.example.backend.entity.Beneficio;
import com.example.backend.exception.BeneficioNotFoundException;
import com.example.backend.exception.SaldoInsuficienteException;
import com.example.backend.repository.BeneficioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para {@link BeneficioServiceImpl}.
 *
 * <p>Cobre todos os cenários de sucesso e falha para as operações
 * CRUD e de transferência.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BeneficioServiceImpl - Testes Unitários")
class BeneficioServiceImplTest {

    @Mock
    private BeneficioRepository beneficioRepository;

    @InjectMocks
    private BeneficioServiceImpl service;

    private Beneficio beneficioA;
    private Beneficio beneficioB;

    @BeforeEach
    void setUp() {
        beneficioA = criarBeneficio(1L, "Beneficio A", "Desc A", new BigDecimal("1000.00"), true);
        beneficioB = criarBeneficio(2L, "Beneficio B", "Desc B", new BigDecimal("500.00"), true);
    }

    // =========================================================================
    // Operações de leitura
    // =========================================================================

    @Nested
    @DisplayName("listarTodos")
    class ListarTodos {

        @Test
        @DisplayName("Deve retornar lista com todos os benefícios")
        void deveRetornarTodosOsBeneficios() {
            when(beneficioRepository.findAll()).thenReturn(List.of(beneficioA, beneficioB));

            List<BeneficioResponse> resultado = service.listarTodos();

            assertThat(resultado).hasSize(2);
            assertThat(resultado.get(0).getNome()).isEqualTo("Beneficio A");
            assertThat(resultado.get(1).getNome()).isEqualTo("Beneficio B");
        }

        @Test
        @DisplayName("Deve retornar lista vazia quando não há benefícios")
        void deveRetornarListaVazia() {
            when(beneficioRepository.findAll()).thenReturn(List.of());

            List<BeneficioResponse> resultado = service.listarTodos();

            assertThat(resultado).isEmpty();
        }
    }

    @Nested
    @DisplayName("listarPorStatus")
    class ListarPorStatus {

        @Test
        @DisplayName("Deve retornar apenas benefícios ativos")
        void deveRetornarApenasBeneficiosAtivos() {
            when(beneficioRepository.findByAtivo(true)).thenReturn(List.of(beneficioA, beneficioB));

            List<BeneficioResponse> resultado = service.listarPorStatus(true);

            assertThat(resultado).hasSize(2);
            assertThat(resultado).allMatch(BeneficioResponse::getAtivo);
        }
    }

    @Nested
    @DisplayName("buscarPorId")
    class BuscarPorId {

        @Test
        @DisplayName("Deve retornar benefício quando ID existe")
        void deveRetornarBeneficioQuandoIdExiste() {
            when(beneficioRepository.findById(1L)).thenReturn(Optional.of(beneficioA));

            BeneficioResponse resultado = service.buscarPorId(1L);

            assertThat(resultado.getId()).isEqualTo(1L);
            assertThat(resultado.getNome()).isEqualTo("Beneficio A");
            assertThat(resultado.getValor()).isEqualByComparingTo(new BigDecimal("1000.00"));
        }

        @Test
        @DisplayName("Deve lançar BeneficioNotFoundException quando ID não existe")
        void deveLancarExcecaoQuandoIdNaoExiste() {
            when(beneficioRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.buscarPorId(99L))
                    .isInstanceOf(BeneficioNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    // =========================================================================
    // Operações de escrita
    // =========================================================================

    @Nested
    @DisplayName("criar")
    class Criar {

        @Test
        @DisplayName("Deve criar benefício com dados válidos")
        void deveCriarBeneficioComDadosValidos() {
            BeneficioRequest request = criarRequest("Novo Beneficio", "Desc", new BigDecimal("300.00"), true);
            Beneficio salvo = criarBeneficio(3L, "Novo Beneficio", "Desc", new BigDecimal("300.00"), true);

            when(beneficioRepository.save(any(Beneficio.class))).thenReturn(salvo);

            BeneficioResponse resultado = service.criar(request);

            assertThat(resultado.getId()).isEqualTo(3L);
            assertThat(resultado.getNome()).isEqualTo("Novo Beneficio");
            assertThat(resultado.getValor()).isEqualByComparingTo(new BigDecimal("300.00"));
            verify(beneficioRepository, times(1)).save(any(Beneficio.class));
        }

        @Test
        @DisplayName("Deve fazer trim do nome e descrição ao criar")
        void deveFazerTrimAoCriar() {
            BeneficioRequest request = criarRequest("  Nome com espaços  ", "  Desc  ", new BigDecimal("100.00"), true);
            Beneficio salvo = criarBeneficio(4L, "Nome com espaços", "Desc", new BigDecimal("100.00"), true);

            when(beneficioRepository.save(any(Beneficio.class))).thenReturn(salvo);

            service.criar(request);

            verify(beneficioRepository).save(argThat(b ->
                    "Nome com espaços".equals(b.getNome()) && "Desc".equals(b.getDescricao())));
        }
    }

    @Nested
    @DisplayName("atualizar")
    class Atualizar {

        @Test
        @DisplayName("Deve atualizar benefício existente")
        void deveAtualizarBeneficioExistente() {
            BeneficioRequest request = criarRequest("Atualizado", "Nova Desc", new BigDecimal("999.00"), false);

            when(beneficioRepository.findById(1L)).thenReturn(Optional.of(beneficioA));
            when(beneficioRepository.save(any(Beneficio.class))).thenAnswer(inv -> inv.getArgument(0));

            BeneficioResponse resultado = service.atualizar(1L, request);

            assertThat(resultado.getNome()).isEqualTo("Atualizado");
            assertThat(resultado.getValor()).isEqualByComparingTo(new BigDecimal("999.00"));
            assertThat(resultado.getAtivo()).isFalse();
        }

        @Test
        @DisplayName("Deve lançar BeneficioNotFoundException ao atualizar ID inexistente")
        void deveLancarExcecaoAoAtualizarIdInexistente() {
            when(beneficioRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.atualizar(99L, criarRequest("X", null, BigDecimal.ONE, true)))
                    .isInstanceOf(BeneficioNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("deletar")
    class Deletar {

        @Test
        @DisplayName("Deve deletar benefício existente sem lançar exceção")
        void deveDeletarBeneficioExistente() {
            when(beneficioRepository.findById(1L)).thenReturn(Optional.of(beneficioA));
            doNothing().when(beneficioRepository).delete(beneficioA);

            assertThatCode(() -> service.deletar(1L)).doesNotThrowAnyException();
            verify(beneficioRepository, times(1)).delete(beneficioA);
        }

        @Test
        @DisplayName("Deve lançar BeneficioNotFoundException ao deletar ID inexistente")
        void deveLancarExcecaoAoDeletarIdInexistente() {
            when(beneficioRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.deletar(99L))
                    .isInstanceOf(BeneficioNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    // =========================================================================
    // Transferência
    // =========================================================================

    @Nested
    @DisplayName("transferir")
    class Transferir {

        @Test
        @DisplayName("Deve realizar transferência com sucesso")
        void deveRealizarTransferenciaComSucesso() {
            when(beneficioRepository.findByIdWithLock(1L)).thenReturn(Optional.of(beneficioA));
            when(beneficioRepository.findByIdWithLock(2L)).thenReturn(Optional.of(beneficioB));
            when(beneficioRepository.save(any(Beneficio.class))).thenAnswer(inv -> inv.getArgument(0));

            service.transferir(criarTransferencia(1L, 2L, new BigDecimal("300.00")));

            assertThat(beneficioA.getValor()).isEqualByComparingTo(new BigDecimal("700.00"));
            assertThat(beneficioB.getValor()).isEqualByComparingTo(new BigDecimal("800.00"));
        }

        @Test
        @DisplayName("Deve lançar SaldoInsuficienteException quando saldo é insuficiente")
        void deveLancarExcecaoQuandoSaldoInsuficiente() {
            when(beneficioRepository.findByIdWithLock(1L)).thenReturn(Optional.of(beneficioA));
            when(beneficioRepository.findByIdWithLock(2L)).thenReturn(Optional.of(beneficioB));

            assertThatThrownBy(() -> service.transferir(criarTransferencia(1L, 2L, new BigDecimal("2000.00"))))
                    .isInstanceOf(SaldoInsuficienteException.class)
                    .hasMessageContaining("Saldo insuficiente");

            // Garante que nenhum save foi chamado
            verify(beneficioRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve lançar IllegalArgumentException quando IDs são iguais")
        void deveLancarExcecaoQuandoIdsIguais() {
            assertThatThrownBy(() -> service.transferir(criarTransferencia(1L, 1L, new BigDecimal("100.00"))))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("mesmo");

            verifyNoInteractions(beneficioRepository);
        }

        @Test
        @DisplayName("Deve lançar BeneficioNotFoundException quando origem não existe")
        void deveLancarExcecaoQuandoOrigemNaoExiste() {
            // fromId=1 < toId=2, então o lock é adquirido primeiro no ID 1 (menor)
            // Se o ID 1 não existe, a exceção é lançada antes de buscar o ID 2
            when(beneficioRepository.findByIdWithLock(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.transferir(criarTransferencia(1L, 2L, new BigDecimal("100.00"))))
                    .isInstanceOf(BeneficioNotFoundException.class);
        }

        @Test
        @DisplayName("Deve transferir valor exato do saldo (saldo zero após transferência)")
        void deveTransferirValorExatoDoSaldo() {
            when(beneficioRepository.findByIdWithLock(1L)).thenReturn(Optional.of(beneficioA));
            when(beneficioRepository.findByIdWithLock(2L)).thenReturn(Optional.of(beneficioB));
            when(beneficioRepository.save(any(Beneficio.class))).thenAnswer(inv -> inv.getArgument(0));

            service.transferir(criarTransferencia(1L, 2L, new BigDecimal("1000.00")));

            assertThat(beneficioA.getValor()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(beneficioB.getValor()).isEqualByComparingTo(new BigDecimal("1500.00"));
        }
    }

    // =========================================================================
    // Métodos auxiliares
    // =========================================================================

    private Beneficio criarBeneficio(Long id, String nome, String descricao, BigDecimal valor, boolean ativo) {
        Beneficio b = new Beneficio();
        b.setId(id);
        b.setNome(nome);
        b.setDescricao(descricao);
        b.setValor(valor);
        b.setAtivo(ativo);
        return b;
    }

    private BeneficioRequest criarRequest(String nome, String descricao, BigDecimal valor, boolean ativo) {
        BeneficioRequest req = new BeneficioRequest();
        req.setNome(nome);
        req.setDescricao(descricao);
        req.setValor(valor);
        req.setAtivo(ativo);
        return req;
    }

    private TransferenciaRequest criarTransferencia(Long fromId, Long toId, BigDecimal amount) {
        TransferenciaRequest req = new TransferenciaRequest();
        req.setFromId(fromId);
        req.setToId(toId);
        req.setAmount(amount);
        return req;
    }
}
