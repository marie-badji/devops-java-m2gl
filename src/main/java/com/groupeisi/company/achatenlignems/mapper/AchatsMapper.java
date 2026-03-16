package com.groupeisi.company.achatenlignems.mapper;


import com.groupeisi.company.achatenlignems.dto.AchatsDTO;
import com.groupeisi.company.achatenlignems.entities.Achats;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AchatsMapper {

    // Entity -> DTO
    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.ref", target = "productRef")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.email", target = "userEmail")
    AchatsDTO toDTO(Achats achat);

    List<AchatsDTO> toDTOList(List<Achats> achats);

    // DTO -> Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "user", ignore = true)
    Achats toEntity(AchatsDTO dto);

    // Mise à jour partielle
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updateEntityFromDTO(AchatsDTO dto, @MappingTarget Achats achat);
}
