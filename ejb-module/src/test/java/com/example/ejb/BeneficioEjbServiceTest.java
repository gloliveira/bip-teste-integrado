package com.example.ejb;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.LockModeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para {@link BeneficioEjbService}.
 *
 * <p>Cobre os cenários de sucesso e de falha da operação de transferência,
 * verificando que as validações, o locking e o rollback funcionam corretamente.</p>
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("BeneficioEjbService - Testes Unitários")
class BeneficioEjbServiceTest {

    @Mock
    private EntityManager em;

    @InjectMocks
    private BeneficioEjbService service;

    private Beneficio beneficioA;
    private Beneficio beneficioB;

    @BeforeEach
    void setUp() {
        beneficioA = new Beneficio("Beneficio A", "Descrição A", new BigDecimal("1000.00"));
        beneficioA.setId(1L);
        beneficioA.setAtivo(true);

        beneficioB = new Beneficio("Beneficio B", "Descrição B", new BigDecimal("500.00"));
        beneficioB.setId(2L);
        beneficioB.setAtivo(true);
    }

    // -------------------------------------------------------------------------
    // Cenários de sucesso
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Deve realizar transferência com sucesso quando há saldo suficiente")
    void deveTransferirComSucesso() {
        when(em.find(eq(Beneficio.class), eq(1L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficioA);
        when(em.find(eq(Beneficio.class), eq(2L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficioB);
        when(em.merge(any(Beneficio.class))).thenAnswer(inv -> inv.getArgument(0));

        service.transfer(1L, 2L, new BigDecimal("300.00"));

        assertEquals(new BigDecimal("700.00"), beneficioA.getValor(),
                "Saldo de origem deve ser reduzido em 300.00");
        assertEquals(new BigDecimal("800.00"), beneficioB.getValor(),
                "Saldo de destino deve ser aumentado em 300.00");
        verify(em, times(1)).merge(beneficioA);
        verify(em, times(1)).merge(beneficioB);
    }

    @Test
    @DisplayName("Deve transferir valor exato do saldo disponível (saldo zero após transferência)")
    void deveTransferirValorExatoDoSaldo() {
        when(em.find(eq(Beneficio.class), eq(1L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficioA);
        when(em.find(eq(Beneficio.class), eq(2L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficioB);
        when(em.merge(any(Beneficio.class))).thenAnswer(inv -> inv.getArgument(0));

        service.transfer(1L, 2L, new BigDecimal("1000.00"));

        assertEquals(BigDecimal.ZERO.setScale(2), beneficioA.getValor().setScale(2),
                "Saldo de origem deve ser zero após transferência do valor total");
        assertEquals(new BigDecimal("1500.00"), beneficioB.getValor());
    }

    // -------------------------------------------------------------------------
    // Cenários de falha - validação de parâmetros
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Deve lançar NullPointerException quando fromId for nulo")
    void deveLancarExcecaoQuandoFromIdNulo() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> service.transfer(null, 2L, new BigDecimal("100.00")));
        assertTrue(ex.getMessage().contains("origem"), "Mensagem deve mencionar 'origem'");
        verifyNoInteractions(em);
    }

    @Test
    @DisplayName("Deve lançar NullPointerException quando toId for nulo")
    void deveLancarExcecaoQuandoToIdNulo() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> service.transfer(1L, null, new BigDecimal("100.00")));
        assertTrue(ex.getMessage().contains("destino"), "Mensagem deve mencionar 'destino'");
        verifyNoInteractions(em);
    }

    @Test
    @DisplayName("Deve lançar NullPointerException quando amount for nulo")
    void deveLancarExcecaoQuandoAmountNulo() {
        NullPointerException ex = assertThrows(NullPointerException.class,
                () -> service.transfer(1L, 2L, null));
        assertTrue(ex.getMessage().contains("valor"), "Mensagem deve mencionar 'valor'");
        verifyNoInteractions(em);
    }

    @Test
    @DisplayName("Deve lançar IllegalArgumentException quando amount for zero")
    void deveLancarExcecaoQuandoAmountZero() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.transfer(1L, 2L, BigDecimal.ZERO));
        assertTrue(ex.getMessage().contains("maior que zero"));
        verifyNoInteractions(em);
    }

    @Test
    @DisplayName("Deve lançar IllegalArgumentException quando amount for negativo")
    void deveLancarExcecaoQuandoAmountNegativo() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.transfer(1L, 2L, new BigDecimal("-50.00")));
        assertTrue(ex.getMessage().contains("maior que zero"));
        verifyNoInteractions(em);
    }

    @Test
    @DisplayName("Deve lançar IllegalArgumentException quando fromId e toId forem iguais")
    void deveLancarExcecaoQuandoIdsIguais() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.transfer(1L, 1L, new BigDecimal("100.00")));
        assertTrue(ex.getMessage().contains("mesmo"));
        verifyNoInteractions(em);
    }

    // -------------------------------------------------------------------------
    // Cenários de falha - entidade não encontrada
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Deve lançar EntityNotFoundException quando benefício de origem não existir")
    void deveLancarExcecaoQuandoOrigemNaoExistir() {
        when(em.find(eq(Beneficio.class), eq(1L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(null);
        when(em.find(eq(Beneficio.class), eq(2L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficioB);

        assertThrows(EntityNotFoundException.class,
                () -> service.transfer(1L, 2L, new BigDecimal("100.00")));
    }

    @Test
    @DisplayName("Deve lançar EntityNotFoundException quando benefício de destino não existir")
    void deveLancarExcecaoQuandoDestinoNaoExistir() {
        when(em.find(eq(Beneficio.class), eq(1L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficioA);
        when(em.find(eq(Beneficio.class), eq(2L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(null);

        assertThrows(EntityNotFoundException.class,
                () -> service.transfer(1L, 2L, new BigDecimal("100.00")));
    }

    // -------------------------------------------------------------------------
    // Cenários de falha - saldo insuficiente
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Deve lançar SaldoInsuficienteException quando saldo for insuficiente")
    void deveLancarExcecaoQuandoSaldoInsuficiente() {
        when(em.find(eq(Beneficio.class), eq(1L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficioA);
        when(em.find(eq(Beneficio.class), eq(2L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficioB);

        SaldoInsuficienteException ex = assertThrows(SaldoInsuficienteException.class,
                () -> service.transfer(1L, 2L, new BigDecimal("1500.00")));

        assertTrue(ex.getMessage().contains("Saldo insuficiente"),
                "Mensagem deve indicar saldo insuficiente");
        // Garante que nenhum merge foi chamado (não houve modificação)
        verify(em, never()).merge(any());
    }

    @Test
    @DisplayName("Deve lançar SaldoInsuficienteException com valor 1 centavo acima do saldo")
    void deveLancarExcecaoQuandoValorUmCentavoAcimaDoSaldo() {
        when(em.find(eq(Beneficio.class), eq(1L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficioA);
        when(em.find(eq(Beneficio.class), eq(2L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficioB);

        assertThrows(SaldoInsuficienteException.class,
                () -> service.transfer(1L, 2L, new BigDecimal("1000.01")));

        verify(em, never()).merge(any());
    }

    // -------------------------------------------------------------------------
    // Verificação de ordenação de lock para prevenção de deadlock
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("Deve adquirir locks na ordem crescente de ID para prevenir deadlock")
    void deveAdquirirLocksNaOrdemCrescenteDeId() {
        // Transferência de ID 5 para ID 2: o lock deve ser adquirido primeiro no ID 2
        Beneficio beneficio2 = new Beneficio("B2", "D2", new BigDecimal("200.00"));
        beneficio2.setId(2L);
        Beneficio beneficio5 = new Beneficio("B5", "D5", new BigDecimal("800.00"));
        beneficio5.setId(5L);

        when(em.find(eq(Beneficio.class), eq(2L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficio2);
        when(em.find(eq(Beneficio.class), eq(5L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(beneficio5);
        when(em.merge(any(Beneficio.class))).thenAnswer(inv -> inv.getArgument(0));

        service.transfer(5L, 2L, new BigDecimal("100.00"));

        // Verifica que o lock foi adquirido primeiro no ID 2 (menor)
        var inOrder = org.mockito.Mockito.inOrder(em);
        inOrder.verify(em).find(Beneficio.class, 2L, LockModeType.PESSIMISTIC_WRITE);
        inOrder.verify(em).find(Beneficio.class, 5L, LockModeType.PESSIMISTIC_WRITE);
    }
}
