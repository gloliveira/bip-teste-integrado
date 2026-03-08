package com.example.backend.controller;

import com.example.backend.dto.BeneficioRequest;
import com.example.backend.dto.TransferenciaRequest;
import com.example.backend.entity.Beneficio;
import com.example.backend.repository.BeneficioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração para {@link BeneficioController}.
 *
 * <p>Utiliza {@link SpringBootTest} com banco H2 em memória para validar
 * o comportamento end-to-end de cada endpoint, incluindo validações de
 * entrada, regras de negócio e respostas HTTP corretas.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("BeneficioController - Testes de Integração")
class BeneficioControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BeneficioRepository beneficioRepository;

    private Beneficio beneficioA;
    private Beneficio beneficioB;

    @BeforeEach
    void setUp() {
        beneficioRepository.deleteAll();

        beneficioA = new Beneficio();
        beneficioA.setNome("Beneficio A");
        beneficioA.setDescricao("Descrição A");
        beneficioA.setValor(new BigDecimal("1000.00"));
        beneficioA.setAtivo(true);
        beneficioA = beneficioRepository.save(beneficioA);

        beneficioB = new Beneficio();
        beneficioB.setNome("Beneficio B");
        beneficioB.setDescricao("Descrição B");
        beneficioB.setValor(new BigDecimal("500.00"));
        beneficioB.setAtivo(false);
        beneficioB = beneficioRepository.save(beneficioB);
    }

    // =========================================================================
    // GET /api/v1/beneficios
    // =========================================================================

    @Nested
    @DisplayName("GET /api/v1/beneficios")
    class GetBeneficios {

        @Test
        @DisplayName("Deve retornar lista com todos os benefícios")
        void deveRetornarTodosOsBeneficios() throws Exception {
            mockMvc.perform(get("/api/v1/beneficios"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].nome", is("Beneficio A")))
                    .andExpect(jsonPath("$[1].nome", is("Beneficio B")));
        }

        @Test
        @DisplayName("Deve retornar apenas benefícios ativos quando filtro ativo=true")
        void deveRetornarApenasBeneficiosAtivos() throws Exception {
            mockMvc.perform(get("/api/v1/beneficios").param("ativo", "true"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].nome", is("Beneficio A")))
                    .andExpect(jsonPath("$[0].ativo", is(true)));
        }

        @Test
        @DisplayName("Deve retornar apenas benefícios inativos quando filtro ativo=false")
        void deveRetornarApenasBeneficiosInativos() throws Exception {
            mockMvc.perform(get("/api/v1/beneficios").param("ativo", "false"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].nome", is("Beneficio B")))
                    .andExpect(jsonPath("$[0].ativo", is(false)));
        }
    }

    // =========================================================================
    // GET /api/v1/beneficios/{id}
    // =========================================================================

    @Nested
    @DisplayName("GET /api/v1/beneficios/{id}")
    class GetBeneficioById {

        @Test
        @DisplayName("Deve retornar benefício quando ID existe")
        void deveRetornarBeneficioQuandoIdExiste() throws Exception {
            mockMvc.perform(get("/api/v1/beneficios/{id}", beneficioA.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(beneficioA.getId().intValue())))
                    .andExpect(jsonPath("$.nome", is("Beneficio A")))
                    .andExpect(jsonPath("$.valor", is(1000.00)));
        }

        @Test
        @DisplayName("Deve retornar 404 quando ID não existe")
        void deveRetornar404QuandoIdNaoExiste() throws Exception {
            mockMvc.perform(get("/api/v1/beneficios/{id}", 9999L))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.status", is(404)))
                    .andExpect(jsonPath("$.message", containsString("9999")));
        }
    }

    // =========================================================================
    // POST /api/v1/beneficios
    // =========================================================================

    @Nested
    @DisplayName("POST /api/v1/beneficios")
    class PostBeneficio {

        @Test
        @DisplayName("Deve criar benefício com dados válidos e retornar 201")
        void deveCriarBeneficioComDadosValidos() throws Exception {
            BeneficioRequest request = criarRequest("Novo Beneficio", "Nova Desc", new BigDecimal("300.00"), true);

            mockMvc.perform(post("/api/v1/beneficios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id", notNullValue()))
                    .andExpect(jsonPath("$.nome", is("Novo Beneficio")))
                    .andExpect(jsonPath("$.valor", is(300.00)));
        }

        @Test
        @DisplayName("Deve retornar 422 quando nome está em branco")
        void deveRetornar422QuandoNomeEmBranco() throws Exception {
            BeneficioRequest request = criarRequest("", "Desc", new BigDecimal("100.00"), true);

            mockMvc.perform(post("/api/v1/beneficios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.status", is(422)))
                    .andExpect(jsonPath("$.fieldErrors", hasSize(greaterThan(0))))
                    .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("nome")));
        }

        @Test
        @DisplayName("Deve retornar 422 quando valor é nulo")
        void deveRetornar422QuandoValorNulo() throws Exception {
            BeneficioRequest request = criarRequest("Nome", "Desc", null, true);

            mockMvc.perform(post("/api/v1/beneficios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("valor")));
        }

        @Test
        @DisplayName("Deve retornar 422 quando valor é negativo")
        void deveRetornar422QuandoValorNegativo() throws Exception {
            BeneficioRequest request = criarRequest("Nome", "Desc", new BigDecimal("-10.00"), true);

            mockMvc.perform(post("/api/v1/beneficios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("valor")));
        }

        @Test
        @DisplayName("Deve retornar 422 quando campo ativo é nulo")
        void deveRetornar422QuandoAtivoNulo() throws Exception {
            BeneficioRequest request = criarRequest("Nome", "Desc", new BigDecimal("100.00"), true);
            request.setAtivo(null);

            mockMvc.perform(post("/api/v1/beneficios")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("ativo")));
        }
    }

    // =========================================================================
    // PUT /api/v1/beneficios/{id}
    // =========================================================================

    @Nested
    @DisplayName("PUT /api/v1/beneficios/{id}")
    class PutBeneficio {

        @Test
        @DisplayName("Deve atualizar benefício existente")
        void deveAtualizarBeneficioExistente() throws Exception {
            BeneficioRequest request = criarRequest("Atualizado", "Nova Desc", new BigDecimal("999.00"), false);

            mockMvc.perform(put("/api/v1/beneficios/{id}", beneficioA.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.nome", is("Atualizado")))
                    .andExpect(jsonPath("$.valor", is(999.00)))
                    .andExpect(jsonPath("$.ativo", is(false)));
        }

        @Test
        @DisplayName("Deve retornar 404 ao atualizar ID inexistente")
        void deveRetornar404AoAtualizarIdInexistente() throws Exception {
            // Usa dados válidos para que a validação Bean não intercepte antes do serviço
            BeneficioRequest request = criarRequest("Nome Válido", "Desc", new BigDecimal("100.00"), true);

            mockMvc.perform(put("/api/v1/beneficios/{id}", 9999L)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }
    }

    // =========================================================================
    // DELETE /api/v1/beneficios/{id}
    // =========================================================================

    @Nested
    @DisplayName("DELETE /api/v1/beneficios/{id}")
    class DeleteBeneficio {

        @Test
        @DisplayName("Deve deletar benefício existente e retornar 204")
        void deveDeletarBeneficioExistente() throws Exception {
            mockMvc.perform(delete("/api/v1/beneficios/{id}", beneficioA.getId()))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Deve retornar 404 ao deletar ID inexistente")
        void deveRetornar404AoDeletarIdInexistente() throws Exception {
            mockMvc.perform(delete("/api/v1/beneficios/{id}", 9999L))
                    .andExpect(status().isNotFound());
        }
    }

    // =========================================================================
    // POST /api/v1/beneficios/transferencia
    // =========================================================================

    @Nested
    @DisplayName("POST /api/v1/beneficios/transferencia")
    class PostTransferencia {

        @Test
        @DisplayName("Deve realizar transferência com sucesso e retornar 204")
        void deveRealizarTransferenciaComSucesso() throws Exception {
            TransferenciaRequest request = criarTransferencia(
                    beneficioA.getId(), beneficioB.getId(), new BigDecimal("300.00"));

            mockMvc.perform(post("/api/v1/beneficios/transferencia")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNoContent());
        }

        @Test
        @DisplayName("Deve retornar 422 quando saldo é insuficiente")
        void deveRetornar422QuandoSaldoInsuficiente() throws Exception {
            TransferenciaRequest request = criarTransferencia(
                    beneficioA.getId(), beneficioB.getId(), new BigDecimal("5000.00"));

            mockMvc.perform(post("/api/v1/beneficios/transferencia")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.message", containsString("Saldo insuficiente")));
        }

        @Test
        @DisplayName("Deve retornar 400 quando IDs são iguais")
        void deveRetornar400QuandoIdsIguais() throws Exception {
            TransferenciaRequest request = criarTransferencia(
                    beneficioA.getId(), beneficioA.getId(), new BigDecimal("100.00"));

            mockMvc.perform(post("/api/v1/beneficios/transferencia")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Deve retornar 422 quando valor de transferência é zero")
        void deveRetornar422QuandoValorZero() throws Exception {
            TransferenciaRequest request = criarTransferencia(
                    beneficioA.getId(), beneficioB.getId(), BigDecimal.ZERO);

            mockMvc.perform(post("/api/v1/beneficios/transferencia")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnprocessableEntity())
                    .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("amount")));
        }

        @Test
        @DisplayName("Deve retornar 404 quando benefício de origem não existe")
        void deveRetornar404QuandoOrigemNaoExiste() throws Exception {
            TransferenciaRequest request = criarTransferencia(9999L, beneficioB.getId(), new BigDecimal("100.00"));

            mockMvc.perform(post("/api/v1/beneficios/transferencia")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }
    }

    // =========================================================================
    // Métodos auxiliares
    // =========================================================================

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
