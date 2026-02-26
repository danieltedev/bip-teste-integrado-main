package com.example.backend.mapper;
import com.example.backend.dto.BeneficioDTO;
import com.example.ejb.model.Beneficio;
import org.springframework.stereotype.Component;

@Component
public class BeneficioMapper {

    public BeneficioDTO toDTO(Beneficio entity) {
        if (entity == null) {
            return null;
        }
        return BeneficioDTO.builder()
                .id(entity.getId())
                .nome(entity.getNome())
                .descricao(entity.getDescricao())
                .valor(entity.getValor())
                .ativo(entity.getAtivo())
                .version(entity.getVersion())
                .build();
    }

    public Beneficio toEntity(BeneficioDTO dto) {
        if (dto == null) {
            return null;
        }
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
