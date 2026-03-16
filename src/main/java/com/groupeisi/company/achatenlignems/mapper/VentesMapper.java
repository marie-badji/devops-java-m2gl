package com.groupeisi.company.achatenlignems.mapper;


import com.groupeisi.company.achatenlignems.dto.VentesDTO;
import com.groupeisi.company.achatenlignems.entities.Ventes;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface VentesMapper {

    // Entity -> DTO
    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.ref", target = "productRef")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "userEmail")
    VentesDTO toDTO(Ventes vente);

    List<VentesDTO> toDTOList(List<Ventes> ventes);

    // DTO -> Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "user", ignore = true)
    Ventes toEntity(VentesDTO dto);

    // Mise à jour partielle
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateEntityFromDTO(VentesDTO dto, @MappingTarget Ventes vente);
}
