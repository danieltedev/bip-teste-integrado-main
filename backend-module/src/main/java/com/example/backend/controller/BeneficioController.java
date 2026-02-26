package com.example.backend.controller;
import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.ErrorResponseDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.backend.service.BeneficioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/beneficios")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Benefícios", description = "Endpoints para gerenciamento de benefícios")
public class BeneficioController {

    private final BeneficioService service;

    @Operation(summary = "Listar todos os benefícios",
               description = "Retorna lista de todos os benefícios cadastrados, com opção de filtrar apenas os ativos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = BeneficioDTO.class)))
    })
    @GetMapping
    public ResponseEntity<List<BeneficioDTO>> listarTodos(
            @Parameter(description = "Filtrar apenas benefícios ativos", example = "true")
            @RequestParam(required = false, defaultValue = "false") boolean apenasAtivos) {
        List<BeneficioDTO> beneficios = apenasAtivos 
                ? service.listarAtivos() 
                : service.listarTodos();
        return ResponseEntity.ok(beneficios);
    }

    @Operation(summary = "Buscar benefício por ID",
               description = "Retorna um benefício específico pelo seu identificador único")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Benefício encontrado",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = BeneficioDTO.class))),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<BeneficioDTO> buscarPorId(
            @Parameter(description = "ID do benefício", example = "1")
            @PathVariable Long id) {
        BeneficioDTO beneficio = service.buscarPorId(id);
        return ResponseEntity.ok(beneficio);
    }

    @Operation(summary = "Buscar benefícios por nome",
               description = "Busca benefícios que contenham o texto fornecido no nome")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de benefícios encontrados",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = BeneficioDTO.class)))
    })
    @GetMapping("/buscar")
    public ResponseEntity<List<BeneficioDTO>> buscarPorNome(
            @Parameter(description = "Nome ou parte do nome do benefício", example = "Vale")
            @RequestParam String nome) {
        List<BeneficioDTO> beneficios = service.buscarPorNome(nome);
        return ResponseEntity.ok(beneficios);
    }

    @Operation(summary = "Criar novo benefício",
               description = "Cria um novo benefício com validações de nome obrigatório e valor não negativo")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Benefício criado com sucesso",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = BeneficioDTO.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping
    public ResponseEntity<BeneficioDTO> criar(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados do benefício a ser criado",
                    required = true,
                    content = @Content(schema = @Schema(implementation = BeneficioDTO.class)))
            @Valid @RequestBody BeneficioDTO dto) {
        BeneficioDTO criado = service.criar(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(criado);
    }

    @Operation(summary = "Atualizar benefício",
               description = "Atualiza os dados de um benefício existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Benefício atualizado com sucesso",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = BeneficioDTO.class))),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Dados inválidos",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<BeneficioDTO> atualizar(
            @Parameter(description = "ID do benefício", example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Novos dados do benefício",
                    required = true,
                    content = @Content(schema = @Schema(implementation = BeneficioDTO.class)))
            @Valid @RequestBody BeneficioDTO dto) {
        BeneficioDTO atualizado = service.atualizar(id, dto);
        return ResponseEntity.ok(atualizado);
    }

    @Operation(summary = "Desativar benefício",
               description = "Marca um benefício como inativo sem removê-lo do sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Benefício desativado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PatchMapping("/{id}/desativar")
    public ResponseEntity<Void> desativar(
            @Parameter(description = "ID do benefício a desativar", example = "1")
            @PathVariable Long id) {
        service.desativar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Deletar benefício",
               description = "Remove permanentemente um benefício do sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Benefício deletado com sucesso"),
        @ApiResponse(responseCode = "404", description = "Benefício não encontrado",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(
            @Parameter(description = "ID do benefício a deletar", example = "1")
            @PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Transferir valor entre benefícios",
               description = "Realiza transferência de valor entre dois benefícios com validações robustas: " +
                           "saldo suficiente, valores positivos, benefícios ativos e diferentes. " +
                           "Utiliza lock pessimista para prevenir lost updates em ambientes concorrentes.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transferência realizada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Validação falhou: saldo insuficiente, IDs inválidos, benefícios inativos, etc.",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = ErrorResponseDTO.class))),
        @ApiResponse(responseCode = "404", description = "Benefício de origem ou destino não encontrado",
                     content = @Content(mediaType = "application/json",
                                      schema = @Schema(implementation = ErrorResponseDTO.class)))
    })
    @PostMapping("/transferir")
    public ResponseEntity<Void> transferir(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dados da transferência: IDs de origem/destino e valor",
                    required = true,
                    content = @Content(schema = @Schema(implementation = TransferenciaDTO.class)))
            @Valid @RequestBody TransferenciaDTO dto) {
        service.transferir(dto);
        return ResponseEntity.ok().build();
    }
    
    @Operation(summary = "Obter estatísticas dos benefícios",
               description = "Retorna estatísticas agregadas: quantidade de benefícios ativos e valor total")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estatísticas calculadas com sucesso",
                     content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/estatisticas")
    public ResponseEntity<Map<String, Object>> obterEstatisticas() {
        long quantidadeAtivos = service.contarAtivos();
        BigDecimal valorTotal = service.valorTotal();
        return ResponseEntity.ok(Map.of(
            "quantidadeAtivos", quantidadeAtivos,
            "valorTotal", valorTotal
        ));
    }
}
