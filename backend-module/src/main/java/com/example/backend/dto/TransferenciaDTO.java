package com.example.backend.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Dados para transferência de valor entre benefícios")
public class TransferenciaDTO {

    @Schema(description = "ID do benefício de origem (quem transfere)", example = "1", required = true)
    @NotNull(message = "ID de origem é obrigatório")
    private Long fromId;

    @Schema(description = "ID do benefício de destino (quem recebe)", example = "2", required = true)
    @NotNull(message = "ID de destino é obrigatório")
    private Long toId;

    @Schema(description = "Valor a ser transferido", example = "100.00", required = true)
    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor deve ser positivo")
    private BigDecimal amount;
    
}
