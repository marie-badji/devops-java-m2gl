package com.groupeisi.company.achatenlignems.mapper;


import com.groupeisi.company.achatenlignems.dto.UserAccountDTO;
import com.groupeisi.company.achatenlignems.entities.UserAccount;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserAccountMapper {

    // Entity -> DTO (le password ne sera pas retourné car ignoré)
    @Mapping(target = "password", ignore = true)
    UserAccountDTO toDTO(UserAccount userAccount);

    List<UserAccountDTO> toDTOList(List<UserAccount> userAccounts);

    // DTO -> Entity (création/modification)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    UserAccount toEntity(UserAccountDTO dto);

    // Mise à jour partielle
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    void updateEntityFromDTO(UserAccountDTO dto, @MappingTarget UserAccount userAccount);
}
