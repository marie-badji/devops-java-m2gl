package com.groupeisi.company.achatenlignems.service;

import com.groupeisi.company.achatenlignems.dto.VentesDTO;
import com.groupeisi.company.achatenlignems.entities.Produits;
import com.groupeisi.company.achatenlignems.entities.UserAccount;
import com.groupeisi.company.achatenlignems.entities.Ventes;
import com.groupeisi.company.achatenlignems.exception.BusinessException;
import com.groupeisi.company.achatenlignems.exception.ResourceNotFoundException;
import com.groupeisi.company.achatenlignems.mapper.VentesMapper;
import com.groupeisi.company.achatenlignems.repository.ProduitsRepository;
import com.groupeisi.company.achatenlignems.repository.UserAccountRepository;
import com.groupeisi.company.achatenlignems.repository.VentesRepository;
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
public class VentesService {

    private final VentesRepository ventesRepository;
    private final ProduitsRepository produitsRepository;
    private final UserAccountRepository userAccountRepository;
    private final VentesMapper ventesMapper;
    private final MessageSource messageSource;

    @Cacheable(value = "ventes")
    @Transactional(readOnly = true)
    public List<VentesDTO> findAll() {
        return ventesMapper.toDTOList(ventesRepository.findAll());
    }

    @Cacheable(value = "vente", key = "#id")
    @Transactional(readOnly = true)
    public VentesDTO findById(Long id) {
        Ventes vente = ventesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("vente.not.found", new Object[]{id}, Locale.FRENCH)));
        return ventesMapper.toDTO(vente);
    }

    @Transactional(readOnly = true)
    public List<VentesDTO> findByUserId(Long userId) {
        return ventesMapper.toDTOList(ventesRepository.findByUserId(userId));
    }

    @Transactional(readOnly = true)
    public List<VentesDTO> findByProductId(Long productId) {
        return ventesMapper.toDTOList(ventesRepository.findByProductId(productId));
    }

    @Transactional(readOnly = true)
    public List<VentesDTO> findByDateRange(Date start, Date end) {
        return ventesMapper.toDTOList(ventesRepository.findByDatePBetween(start, end));
    }

    @CacheEvict(value = {"ventes", "produits", "produit"}, allEntries = true)
    public VentesDTO create(VentesDTO dto) {
        Produits produit = produitsRepository.findById(dto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("produit.not.found", new Object[]{dto.getProductId()}, Locale.FRENCH)));

        if (produit.getStock() < dto.getQuantity()) {
            log.warn("Stock insuffisant pour le produit {} : stock={}, demandé={}",
                    produit.getRef(), produit.getStock(), dto.getQuantity());
            throw new BusinessException(
                    messageSource.getMessage("vente.stock.insuffisant",
                            new Object[]{produit.getStock(), dto.getQuantity()}, Locale.FRENCH));
        }

        UserAccount user = userAccountRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("user.not.found", new Object[]{dto.getUserId()}, Locale.FRENCH)));

        produit.setStock(produit.getStock() - dto.getQuantity());
        produitsRepository.save(produit);
        log.info("Stock mis à jour pour produit {} : nouveau stock={}", produit.getRef(), produit.getStock());

        Ventes vente = ventesMapper.toEntity(dto);
        vente.setProduct(produit);
        vente.setUser(user);
        vente.setDateP(new Date());
        return ventesMapper.toDTO(ventesRepository.save(vente));
    }

    @CacheEvict(value = {"vente", "ventes"}, allEntries = true)
    public VentesDTO update(Long id, VentesDTO dto) {
        Ventes vente = ventesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("vente.not.found", new Object[]{id}, Locale.FRENCH)));
        ventesMapper.updateEntityFromDTO(dto, vente);
        if (dto.getProductId() != null) {
            Produits produit = produitsRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            messageSource.getMessage("produit.not.found", new Object[]{dto.getProductId()}, Locale.FRENCH)));
            vente.setProduct(produit);
        }
        if (dto.getUserId() != null) {
            UserAccount user = userAccountRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            messageSource.getMessage("user.not.found", new Object[]{dto.getUserId()}, Locale.FRENCH)));
            vente.setUser(user);
        }
        return ventesMapper.toDTO(ventesRepository.save(vente));
    }

    @CacheEvict(value = {"vente", "ventes"}, allEntries = true)
    public void delete(Long id) {
        if (!ventesRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    messageSource.getMessage("vente.not.found", new Object[]{id}, Locale.FRENCH));
        }
        ventesRepository.deleteById(id);
    }
}