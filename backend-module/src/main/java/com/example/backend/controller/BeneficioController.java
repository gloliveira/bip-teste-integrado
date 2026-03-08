package com.example.backend.controller;

import com.example.backend.dto.BeneficioRequest;
import com.example.backend.dto.BeneficioResponse;
import com.example.backend.dto.ErrorResponse;
import com.example.backend.dto.TransferenciaRequest;
import com.example.backend.service.BeneficioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para operações sobre Benefícios.
 *
 * <p>Expõe os endpoints CRUD e a operação de transferência,
 * com documentação OpenAPI/Swagger completa.</p>
 */
@RestController
@RequestMapping("/api/v1/beneficios")
@Tag(name = "Benefícios", description = "Operações CRUD e transferência de benefícios")
@CrossOrigin(origins = "*")
public class BeneficioController {

    private final BeneficioService beneficioService;

    public BeneficioController(BeneficioService beneficioService) {
        this.beneficioService = beneficioService;
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/beneficios
    // -------------------------------------------------------------------------

    @GetMapping
    @Operation(
            summary = "Listar benefícios",
            description = "Retorna todos os benefícios cadastrados. Opcionalmente filtra por status ativo."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = BeneficioResponse.class))))
    })
    public ResponseEntity<List<BeneficioResponse>> listar(
            @Parameter(description = "Filtrar por status ativo (true/false). Se omitido, retorna todos.")
            @RequestParam(required = false) Boolean ativo) {

        List<BeneficioResponse> beneficios = (ativo != null)
                ? beneficioService.listarPorStatus(ativo)
                : beneficioService.listarTodos();

        return ResponseEntity.ok(beneficios);
    }

    // -------------------------------------------------------------------------
    // GET /api/v1/beneficios/{id}
    // -------------------------------------------------------------------------

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar benefício por ID",
            description = "Retorna os dados de um benefício específico pelo seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Benefício encontrado",
                    content = @Content(schema = @Schema(implementation = BeneficioResponse.class))),
            @ApiResponse(responseCode = "404", description = "Benefício não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<BeneficioResponse> buscarPorId(
            @Parameter(description = "ID do benefício", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(beneficioService.buscarPorId(id));
    }

    // -------------------------------------------------------------------------
    // POST /api/v1/beneficios
    // -------------------------------------------------------------------------

    @PostMapping
    @Operation(
            summary = "Criar benefício",
            description = "Cria um novo benefício com os dados fornecidos."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Benefício criado com sucesso",
                    content = @Content(schema = @Schema(implementation = BeneficioResponse.class))),
            @ApiResponse(responseCode = "422", description = "Dados de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<BeneficioResponse> criar(
            @Valid @RequestBody BeneficioRequest request) {
        BeneficioResponse criado = beneficioService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    // -------------------------------------------------------------------------
    // PUT /api/v1/beneficios/{id}
    // -------------------------------------------------------------------------

    @PutMapping("/{id}")
    @Operation(
            summary = "Atualizar benefício",
            description = "Atualiza completamente os dados de um benefício existente."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Benefício atualizado com sucesso",
                    content = @Content(schema = @Schema(implementation = BeneficioResponse.class))),
            @ApiResponse(responseCode = "404", description = "Benefício não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Dados de entrada inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<BeneficioResponse> atualizar(
            @Parameter(description = "ID do benefício a atualizar", required = true)
            @PathVariable Long id,
            @Valid @RequestBody BeneficioRequest request) {
        return ResponseEntity.ok(beneficioService.atualizar(id, request));
    }

    // -------------------------------------------------------------------------
    // DELETE /api/v1/beneficios/{id}
    // -------------------------------------------------------------------------

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Remover benefício",
            description = "Remove permanentemente um benefício pelo seu identificador."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Benefício removido com sucesso"),
            @ApiResponse(responseCode = "404", description = "Benefício não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID do benefício a remover", required = true)
            @PathVariable Long id) {
        beneficioService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    // -------------------------------------------------------------------------
    // POST /api/v1/beneficios/transferencia
    // -------------------------------------------------------------------------

    @PostMapping("/transferencia")
    @Operation(
            summary = "Transferir valor entre benefícios",
            description = "Transfere um valor monetário do benefício de origem para o de destino. "
                    + "A operação é atômica: ou ambos os saldos são atualizados, ou nenhum é. "
                    + "Utiliza locking pessimista para garantir consistência em alta concorrência."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Transferência realizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Parâmetros inválidos (ex: IDs iguais)",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Benefício de origem ou destino não encontrado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Saldo insuficiente ou dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> transferir(
            @Valid @RequestBody TransferenciaRequest request) {
        beneficioService.transferir(request);
        return ResponseEntity.noContent().build();
    }
}
