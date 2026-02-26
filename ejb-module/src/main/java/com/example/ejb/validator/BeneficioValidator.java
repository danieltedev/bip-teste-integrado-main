package com.example.ejb.validator;
import com.example.ejb.model.Beneficio;
import com.example.ejb.validator.rule.*;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Stateless;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Stateless
public class BeneficioValidator {

    private List<TransferenciaValidationRule> rules;

    @PostConstruct
    public void init() {
        rules = new ArrayList<>();
        rules.add(new IdsValidosRule());
        rules.add(new IdsDiferentesRule());
        rules.add(new ValorPositivoRule());
        rules.add(new BeneficiosExistemRule());
        rules.add(new BeneficiosAtivosRule());
        rules.add(new SaldoSuficienteRule());
    }

    public boolean podeTransferir(Long fromId, Long toId, BigDecimal amount, 
                                   Beneficio from, Beneficio to) {
        return rules.stream()
                .allMatch(rule -> rule.isValid(fromId, toId, amount, from, to));
    }

    public String obterMotivoFalhaTransferencia(Long fromId, Long toId, BigDecimal amount, 
                                                 Beneficio from, Beneficio to) {
        return rules.stream()
                .filter(rule -> !rule.isValid(fromId, toId, amount, from, to))
                .map(TransferenciaValidationRule::getErrorMessage)
                .findFirst()
                .orElse(null);
    }
    
}
