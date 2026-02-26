package com.example.ejb.validator.rule;
import com.example.ejb.model.Beneficio;
import java.math.BigDecimal;

public interface TransferenciaValidationRule {

    boolean isValid(Long fromId, Long toId, BigDecimal amount, Beneficio from, Beneficio to);
    
    String getErrorMessage();
    
}
