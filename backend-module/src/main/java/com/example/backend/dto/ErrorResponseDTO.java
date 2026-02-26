package com.example.backend.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Representação padronizada de erros da API")
public class ErrorResponseDTO {
    @Schema(description = "Código de status HTTP", example = "400")
    private int status;

    @Schema(description = "Mensagem de erro principal", example = "Operação inválida")
    private String message;

    @Schema(description = "Detalhes adicionais sobre o erro", example = "Saldo insuficiente para transferência")
    private String details;

    @Schema(description = "Timestamp do erro", example = "2026-02-24T10:30:00")
    private LocalDateTime timestamp;
    
    @Schema(description = "Caminho da requisição que gerou o erro", example = "/api/v1/beneficios/transferir")
    private String path;
}
