package com.example.ejb.validator.rule;
import com.example.ejb.model.Beneficio;
import java.math.BigDecimal;

public class IdsValidosRule implements TransferenciaValidationRule {

    @Override
    public boolean isValid(Long fromId, Long toId, BigDecimal amount, Beneficio from, Beneficio to) {
        return fromId != null && toId != null;
    }

    @Override
    public String getErrorMessage() {
        return "IDs não podem ser nulos";
    }
    
}
