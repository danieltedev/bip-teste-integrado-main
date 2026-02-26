package com.example.ejb;
import com.example.ejb.model.Beneficio;
import jakarta.ejb.Remote;
import java.math.BigDecimal;
import java.util.List;

@Remote
public interface BeneficioEjbServiceRemote {
    
    List<Beneficio> listarTodos();
    
    List<Beneficio> listarAtivos();
    
    Beneficio buscarPorId(Long id);
    
    List<Beneficio> buscarPorNome(String nome);
    
    Beneficio criar(Beneficio beneficio);
    
    Beneficio atualizar(Long id, Beneficio beneficio);
    
    void desativar(Long id);
    
    void deletar(Long id);
    
    void transfer(Long fromId, Long toId, BigDecimal amount);
    
    long contarAtivos();
    
    BigDecimal valorTotal();
}
