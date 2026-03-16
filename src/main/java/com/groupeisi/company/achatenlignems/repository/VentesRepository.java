package com.groupeisi.company.achatenlignems.repository;


import com.groupeisi.company.achatenlignems.entities.Ventes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface VentesRepository extends JpaRepository<Ventes, Long> {

    List<Ventes> findByUserId(Long userId);

    List<Ventes> findByProductId(Long productId);

    List<Ventes> findByDatePBetween(Date start, Date end);
}
