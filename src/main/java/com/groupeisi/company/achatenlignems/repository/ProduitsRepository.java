package com.groupeisi.company.achatenlignems.repository;


import com.groupeisi.company.achatenlignems.entities.Produits;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProduitsRepository extends JpaRepository<Produits, Long> {

    Optional<Produits> findByRef(String ref);

    boolean existsByRef(String ref);

    List<Produits> findByUserId(Long userId);

    List<Produits> findByNameContainingIgnoreCase(String name);
}
