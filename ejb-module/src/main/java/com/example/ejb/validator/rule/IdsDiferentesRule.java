package com.example.ejb.validator.rule;
import com.example.ejb.model.Beneficio;
import java.math.BigDecimal;

public class IdsDiferentesRule implements TransferenciaValidationRule {

    @Override
    public boolean isValid(Long fromId, Long toId, BigDecimal amount, Beneficio from, Beneficio to) {
        return !fromId.equals(toId);
    }

    @Override
    public String getErrorMessage() {
        return "Não é possível transferir para o mesmo benefício";
    }
    
}
