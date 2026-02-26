package com.example.backend.service;
import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferenciaDTO;
import com.example.ejb.BeneficioEjbServiceRemote;
import com.example.ejb.model.Beneficio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class BeneficioService {

    private final BeneficioEjbServiceRemote ejbService;
    public List<BeneficioDTO> listarTodos() {
        log.info("Listando todos os benefícios");
        return ejbService.listarTodos().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<BeneficioDTO> listarAtivos() {
        log.info("Listando benefícios ativos");
        return ejbService.listarAtivos().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BeneficioDTO buscarPorId(Long id) {
        log.info("Buscando benefício por ID: {}", id);
        return convertToDTO(ejbService.buscarPorId(id));
    }

    public List<BeneficioDTO> buscarPorNome(String nome) {
        log.info("Buscando benefícios com nome: {}", nome);
        return ejbService.buscarPorNome(nome).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public BeneficioDTO criar(BeneficioDTO dto) {
        log.info("Criando novo benefício: {}", dto.getNome());
        Beneficio entity = convertToEntity(dto);
        return convertToDTO(ejbService.criar(entity));
    }

    public BeneficioDTO atualizar(Long id, BeneficioDTO dto) {
        log.info("Atualizando benefício ID: {}", id);
        Beneficio entity = convertToEntity(dto);
        return convertToDTO(ejbService.atualizar(id, entity));
    }

    public void desativar(Long id) {
        log.info("Desativando benefício ID: {}", id);
        ejbService.desativar(id);
    }

    public void deletar(Long id) {
        log.info("Deletando benefício ID: {}", id);
        ejbService.deletar(id);
    }

    public void transferir(TransferenciaDTO dto) {
        log.info("Transferindo {} de {} para {}", 
                dto.getAmount(), dto.getFromId(), dto.getToId());
        ejbService.transfer(dto.getFromId(), dto.getToId(), dto.getAmount());
    }

    public long contarAtivos() {
        log.info("Contando benefícios ativos");
        return ejbService.contarAtivos();
    }

    public BigDecimal valorTotal() {
        log.info("Calculando valor total dos benefícios ativos");
        return ejbService.valorTotal();
    }

    private BeneficioDTO convertToDTO(Beneficio entity) {
        if (entity == null) return null;
        BeneficioDTO dto = new BeneficioDTO();
        dto.setId(entity.getId());
        dto.setNome(entity.getNome());
        dto.setDescricao(entity.getDescricao());
        dto.setValor(entity.getValor());
        dto.setAtivo(entity.getAtivo());
        dto.setVersion(entity.getVersion());
        return dto;
    }

    private Beneficio convertToEntity(BeneficioDTO dto) {
        if (dto == null) return null;
        Beneficio entity = new Beneficio();
        entity.setId(dto.getId());
        entity.setNome(dto.getNome());
        entity.setDescricao(dto.getDescricao());
        entity.setValor(dto.getValor());
        entity.setAtivo(dto.getAtivo());
        entity.setVersion(dto.getVersion());
        return entity;
    }
    
}
