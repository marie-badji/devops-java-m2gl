package com.groupeisi.company.achatenlignems.service;

import com.groupeisi.company.achatenlignems.dto.AchatsDTO;
import com.groupeisi.company.achatenlignems.entities.Achats;
import com.groupeisi.company.achatenlignems.entities.Produits;
import com.groupeisi.company.achatenlignems.entities.UserAccount;
import com.groupeisi.company.achatenlignems.exception.BusinessException;
import com.groupeisi.company.achatenlignems.exception.ResourceNotFoundException;
import com.groupeisi.company.achatenlignems.mapper.AchatsMapper;
import com.groupeisi.company.achatenlignems.repository.AchatsRepository;
import com.groupeisi.company.achatenlignems.repository.ProduitsRepository;
import com.groupeisi.company.achatenlignems.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class AchatsService {

    private final AchatsRepository achatsRepository;
    private final ProduitsRepository produitsRepository;
    private final UserAccountRepository userAccountRepository;
    private final AchatsMapper achatsMapper;
    private final MessageSource messageSource;

    @Cacheable(value = "achats")
    @Transactional(readOnly = true)
    public List<AchatsDTO> findAll() {
        return achatsMapper.toDTOList(achatsRepository.findAll());
    }

    @Cacheable(value = "achat", key = "#id")
    @Transactional(readOnly = true)
    public AchatsDTO findById(Long id) {
        Achats achat = achatsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("achat.not.found", new Object[]{id}, Locale.FRENCH)));
        return achatsMapper.toDTO(achat);
    }

    @Transactional(readOnly = true)
    public List<AchatsDTO> findByUserId(Long userId) {
        return achatsMapper.toDTOList(achatsRepository.findByUserId(userId));
    }

    @Transactional(readOnly = true)
    public List<AchatsDTO> findByProductId(Long productId) {
        return achatsMapper.toDTOList(achatsRepository.findByProductId(productId));
    }

    @Transactional(readOnly = true)
    public List<AchatsDTO> findByDateRange(Date start, Date end) {
        return achatsMapper.toDTOList(achatsRepository.findByDatePBetween(start, end));
    }

    @CacheEvict(value = {"achats", "produits", "produit"}, allEntries = true)
    public AchatsDTO create(AchatsDTO dto) {
        Produits produit = produitsRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("produit.not.found", new Object[]{dto.getProductId()}, Locale.FRENCH)));

        if (produit.getStock() < dto.getQuantity()) {
            log.warn("Stock insuffisant pour le produit {} : stock={}, demandé={}",
                    produit.getRef(), produit.getStock(), dto.getQuantity());
            throw new BusinessException(
                    messageSource.getMessage("achat.stock.insuffisant",
                            new Object[]{produit.getStock(), dto.getQuantity()}, Locale.FRENCH));
        }

        UserAccount user = userAccountRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("user.not.found", new Object[]{dto.getUserId()}, Locale.FRENCH)));

        produit.setStock(produit.getStock() - dto.getQuantity());
        produitsRepository.save(produit);
        log.info("Stock mis à jour pour produit {} : nouveau stock={}", produit.getRef(), produit.getStock());

        Achats achat = achatsMapper.toEntity(dto);
        achat.setProduct(produit);
        achat.setUser(user);
        achat.setDateP(new Date());
        return achatsMapper.toDTO(achatsRepository.save(achat));
    }

    @CacheEvict(value = {"achat", "achats"}, allEntries = true)
    public AchatsDTO update(Long id, AchatsDTO dto) {
        Achats achat = achatsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("achat.not.found", new Object[]{id}, Locale.FRENCH)));
        achatsMapper.updateEntityFromDTO(dto, achat);
        if (dto.getProductId() != null) {
            Produits produit = produitsRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            messageSource.getMessage("produit.not.found", new Object[]{dto.getProductId()}, Locale.FRENCH)));
            achat.setProduct(produit);
        }
        if (dto.getUserId() != null) {
            UserAccount user = userAccountRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            messageSource.getMessage("user.not.found", new Object[]{dto.getUserId()}, Locale.FRENCH)));
            achat.setUser(user);
        }
        return achatsMapper.toDTO(achatsRepository.save(achat));
    }

    @CacheEvict(value = {"achat", "achats"}, allEntries = true)
    public void delete(Long id) {
        if (!achatsRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    messageSource.getMessage("achat.not.found", new Object[]{id}, Locale.FRENCH));
        }
        achatsRepository.deleteById(id);
    }
}