package com.example.ejb.validator.rule;
import com.example.ejb.model.Beneficio;
import java.math.BigDecimal;

public class ValorPositivoRule implements TransferenciaValidationRule {

    @Override
    public boolean isValid(Long fromId, Long toId, BigDecimal amount, Beneficio from, Beneficio to) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    public String getErrorMessage() {
        return "Valor deve ser positivo";
    }
    
}
