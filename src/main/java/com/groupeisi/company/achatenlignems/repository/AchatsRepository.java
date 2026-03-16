package com.groupeisi.company.achatenlignems.repository;


import com.groupeisi.company.achatenlignems.entities.Achats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface AchatsRepository extends JpaRepository<Achats, Long> {

    List<Achats> findByUserId(Long userId);

    List<Achats> findByProductId(Long productId);

    List<Achats> findByDatePBetween(Date start, Date end);
}
