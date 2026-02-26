package com.example.ejb.validator.rule;
import com.example.ejb.model.Beneficio;
import java.math.BigDecimal;

public class SaldoSuficienteRule implements TransferenciaValidationRule {

    @Override
    public boolean isValid(Long fromId, Long toId, BigDecimal amount, Beneficio from, Beneficio to) {
        return from.getValor().compareTo(amount) >= 0;
    }

    @Override
    public String getErrorMessage() {
        return "Saldo insuficiente";
    }
    
}
