package com.example.ejb.repository;
import com.example.ejb.model.Beneficio;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;

@Stateless
public class BeneficioRepository {

    @PersistenceContext(unitName = "BeneficioPU")
    private EntityManager em;

    public List<Beneficio> findAll() {
        return em.createQuery("SELECT b FROM Beneficio b", Beneficio.class)
                .getResultList();
    }

    public List<Beneficio> findByAtivo(boolean ativo) {
        return em.createQuery("SELECT b FROM Beneficio b WHERE b.ativo = :ativo", Beneficio.class)
                .setParameter("ativo", ativo)
                .getResultList();
    }

    public Optional<Beneficio> findById(Long id) {
        return Optional.ofNullable(em.find(Beneficio.class, id));
    }

    public Beneficio findByIdWithLock(Long id) {
        return em.find(Beneficio.class, id, LockModeType.PESSIMISTIC_WRITE);
    }

    public List<Beneficio> findByNome(String nome) {
        return em.createQuery("SELECT b FROM Beneficio b WHERE LOWER(b.nome) LIKE LOWER(:nome)", Beneficio.class)
                .setParameter("nome", "%" + nome + "%")
                .getResultList();
    }

    public Beneficio save(Beneficio beneficio) {
        if (beneficio.getId() == null) {
            em.persist(beneficio);
            return beneficio;
        }
        return em.merge(beneficio);
    }

    public void delete(Beneficio beneficio) {
        em.remove(em.contains(beneficio) ? beneficio : em.merge(beneficio));
    }

    public long countAtivos() {
        return em.createQuery("SELECT COUNT(b) FROM Beneficio b WHERE b.ativo = true", Long.class)
                .getSingleResult();
    }
    
}
