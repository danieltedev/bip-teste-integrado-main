package com.example.ejb.validator.rule;
import com.example.ejb.model.Beneficio;
import java.math.BigDecimal;

public class BeneficiosExistemRule implements TransferenciaValidationRule {
    
    @Override
    public boolean isValid(Long fromId, Long toId, BigDecimal amount, Beneficio from, Beneficio to) {
        return from != null && to != null;
    }

    @Override
    public String getErrorMessage() {
        return "Benefício não encontrado";
    }
    
}
