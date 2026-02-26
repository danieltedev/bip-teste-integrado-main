package com.example.ejb.validator.rule;
import com.example.ejb.model.Beneficio;
import java.math.BigDecimal;

public class BeneficiosAtivosRule implements TransferenciaValidationRule {

    @Override
    public boolean isValid(Long fromId, Long toId, BigDecimal amount, Beneficio from, Beneficio to) {
        return from.getAtivo() && to.getAtivo();
    }

    @Override
    public String getErrorMessage() {
        return "Benefícios devem estar ativos";
    }
    
}
