package com.example.ejb;
import com.example.ejb.model.Beneficio;
import com.example.ejb.repository.BeneficioRepository;
import com.example.ejb.validator.BeneficioValidator;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.util.List;

@Stateless(name = "BeneficioEjbService", mappedName = "BeneficioEjbServiceRemote")
public class BeneficioEjbService implements BeneficioEjbServiceRemote, BeneficioEjbServiceLocal {

    @EJB
    private BeneficioRepository repository;

    @EJB
    private BeneficioValidator validator;

    @Inject
    private Validator beanValidator;

    @Override
    public List<Beneficio> listarTodos() {
        return repository.findAll();
    }

    @Override
    public List<Beneficio> listarAtivos() {
        return repository.findByAtivo(true);
    }

    @Override
    public Beneficio buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Benefício não encontrado"));
    }

    @Override
    public List<Beneficio> buscarPorNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public Beneficio criar(Beneficio beneficio) {
        beneficio.setId(null);
        return repository.save(beneficio);
    }

    @Override
    public Beneficio atualizar(Long id, Beneficio beneficioAtualizado) {
        Beneficio existente = buscarPorId(id);
        existente.setNome(beneficioAtualizado.getNome());
        existente.setDescricao(beneficioAtualizado.getDescricao());
        existente.setValor(beneficioAtualizado.getValor());
        existente.setAtivo(beneficioAtualizado.getAtivo());
        return repository.save(existente);
    }

    @Override
    public void desativar(Long id) {
        Beneficio beneficio = buscarPorId(id);
        beneficio.setAtivo(false);
        repository.save(beneficio);
    }

    @Override
    public void deletar(Long id) {
        Beneficio beneficio = buscarPorId(id);
        repository.delete(beneficio);
    }

    @Override
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Beneficio from = repository.findByIdWithLock(fromId);
        Beneficio to = repository.findByIdWithLock(toId);
        if (!validator.podeTransferir(fromId, toId, amount, from, to)) {
            String motivo = validator.obterMotivoFalhaTransferencia(fromId, toId, amount, from, to);
            throw new IllegalStateException(motivo);
        }
        from.setValor(from.getValor().subtract(amount));
        to.setValor(to.getValor().add(amount));
        repository.save(from);
        repository.save(to);
    }

    @Override
    public long contarAtivos() {
        return repository.countAtivos();
    }

    @Override
    public BigDecimal valorTotal() {
        return repository.findByAtivo(true).stream()
                .map(Beneficio::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
}
