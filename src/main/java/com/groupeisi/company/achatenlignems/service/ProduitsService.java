package com.groupeisi.company.achatenlignems.service;

import com.groupeisi.company.achatenlignems.dto.ProduitsDTO;
import com.groupeisi.company.achatenlignems.entities.Produits;
import com.groupeisi.company.achatenlignems.entities.UserAccount;
import com.groupeisi.company.achatenlignems.exception.ResourceAlreadyExistsException;
import com.groupeisi.company.achatenlignems.exception.ResourceNotFoundException;
import com.groupeisi.company.achatenlignems.mapper.ProduitsMapper;
import com.groupeisi.company.achatenlignems.repository.ProduitsRepository;
import com.groupeisi.company.achatenlignems.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class ProduitsService {

    private final ProduitsRepository produitsRepository;
    private final UserAccountRepository userAccountRepository;
    private final ProduitsMapper produitsMapper;
    private final MessageSource messageSource;

    @Cacheable(value = "produits")
    @Transactional(readOnly = true)
    public List<ProduitsDTO> findAll() {
        return produitsMapper.toDTOList(produitsRepository.findAll());
    }

    @Cacheable(value = "produit", key = "#id")
    @Transactional(readOnly = true)
    public ProduitsDTO findById(Long id) {
        Produits produit = produitsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("produit.not.found", new Object[]{id}, Locale.FRENCH)));
        return produitsMapper.toDTO(produit);
    }

    @Transactional(readOnly = true)
    public List<ProduitsDTO> findByUserId(Long userId) {
        return produitsMapper.toDTOList(produitsRepository.findByUserId(userId));
    }

    @Transactional(readOnly = true)
    public List<ProduitsDTO> searchByName(String name) {
        return produitsMapper.toDTOList(produitsRepository.findByNameContainingIgnoreCase(name));
    }

    @CacheEvict(value = "produits", allEntries = true)
    public ProduitsDTO create(ProduitsDTO dto) {
        if (produitsRepository.existsByRef(dto.getRef())) {
            throw new ResourceAlreadyExistsException(
                    messageSource.getMessage("produit.ref.already.exists", new Object[]{dto.getRef()}, Locale.FRENCH));
        }
        UserAccount user = userAccountRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("user.not.found", new Object[]{dto.getUserId()}, Locale.FRENCH)));
        Produits produit = produitsMapper.toEntity(dto);
        produit.setUser(user);
        return produitsMapper.toDTO(produitsRepository.save(produit));
    }

    @CachePut(value = "produit", key = "#id")
    @CacheEvict(value = "produits", allEntries = true)
    public ProduitsDTO update(Long id, ProduitsDTO dto) {
        Produits produit = produitsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("produit.not.found", new Object[]{id}, Locale.FRENCH)));
        if (!produit.getRef().equals(dto.getRef()) && produitsRepository.existsByRef(dto.getRef())) {
            throw new ResourceAlreadyExistsException(
                    messageSource.getMessage("produit.ref.already.used", new Object[]{dto.getRef()}, Locale.FRENCH));
        }
        produitsMapper.updateEntityFromDTO(dto, produit);
        if (dto.getUserId() != null) {
            UserAccount user = userAccountRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            messageSource.getMessage("user.not.found", new Object[]{dto.getUserId()}, Locale.FRENCH)));
            produit.setUser(user);
        }
        return produitsMapper.toDTO(produitsRepository.save(produit));
    }

    @CacheEvict(value = {"produit", "produits"}, allEntries = true)
    public void delete(Long id) {
        if (!produitsRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    messageSource.getMessage("produit.not.found", new Object[]{id}, Locale.FRENCH));
        }
        produitsRepository.deleteById(id);
    }
}