package com.example.backend.dto;
import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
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
@Schema(description = "Representação de um benefício no sistema")
public class BeneficioDTO {
    @Schema(description = "Identificador único do benefício", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @Schema(description = "Nome do benefício", example = "Vale Alimentação", required = true)
    @NotBlank(message = "Nome é obrigatório")
    private String nome;

    @Schema(description = "Descrição detalhada do benefício", example = "Benefício para alimentação dos colaboradores")
    private String descricao;

    @Schema(description = "Valor monetário do benefício", example = "500.00", required = true)
    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.0", message = "Valor não pode ser negativo")
    private BigDecimal valor;

    @Schema(description = "Indica se o benefício está ativo", example = "true")
    private Boolean ativo;

    @Schema(description = "Versão para controle de concorrência otimista", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long version;
}
