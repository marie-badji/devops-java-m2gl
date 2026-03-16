package com.groupeisi.company.achatenlignems.mapper;


import com.groupeisi.company.achatenlignems.dto.ProduitsDTO;
import com.groupeisi.company.achatenlignems.entities.Produits;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProduitsMapper {

    // Entity -> DTO
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "userEmail")
    ProduitsDTO toDTO(Produits produit);

    List<ProduitsDTO> toDTOList(List<Produits> produits);

    // DTO -> Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    Produits toEntity(ProduitsDTO dto);

    // Mise à jour partielle
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateEntityFromDTO(ProduitsDTO dto, @MappingTarget Produits produit);
}
