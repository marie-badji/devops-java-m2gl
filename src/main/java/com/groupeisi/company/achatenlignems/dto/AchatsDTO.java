package com.groupeisi.company.achatenlignems.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AchatsDTO {

    private Long id;

    @NotNull(message = "La date est obligatoire")
    private Date dateP;

    @NotNull(message = "La quantité est obligatoire")
    @Positive(message = "La quantité doit être positive")
    private Double quantity;

    @NotNull(message = "L'ID produit est obligatoire")
    private Long productId;

    private String productRef;
    private String productName;

    @NotNull(message = "L'ID utilisateur est obligatoire")
    private Long userId;

    private String userEmail;
}
