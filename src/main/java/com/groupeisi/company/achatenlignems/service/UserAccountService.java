package com.groupeisi.company.achatenlignems.service;

import com.groupeisi.company.achatenlignems.dto.UserAccountDTO;
import com.groupeisi.company.achatenlignems.entities.UserAccount;
import com.groupeisi.company.achatenlignems.exception.ResourceAlreadyExistsException;
import com.groupeisi.company.achatenlignems.exception.ResourceNotFoundException;
import com.groupeisi.company.achatenlignems.mapper.UserAccountMapper;
import com.groupeisi.company.achatenlignems.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final UserAccountMapper userAccountMapper;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    @Cacheable(value = "users")
    @Transactional(readOnly = true)
    public List<UserAccountDTO> findAll() {
        return userAccountMapper.toDTOList(userAccountRepository.findAll());
    }

    @Cacheable(value = "user", key = "#id")
    @Transactional(readOnly = true)
    public UserAccountDTO findById(Long id) {
        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("user.not.found", new Object[]{id}, Locale.FRENCH)));
        return userAccountMapper.toDTO(user);
    }

    @CacheEvict(value = "users", allEntries = true)
    public UserAccountDTO create(UserAccountDTO dto) {
        if (userAccountRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceAlreadyExistsException(
                    messageSource.getMessage("user.already.exists", new Object[]{dto.getEmail()}, Locale.FRENCH));
        }
        UserAccount user = userAccountMapper.toEntity(dto);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(UserAccount.Role.USER);
        return userAccountMapper.toDTO(userAccountRepository.save(user));
    }

    @CachePut(value = "user", key = "#id")
    @CacheEvict(value = "users", allEntries = true)
    public UserAccountDTO update(Long id, UserAccountDTO dto) {
        UserAccount user = userAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("user.not.found", new Object[]{id}, Locale.FRENCH)));
        if (!user.getEmail().equals(dto.getEmail()) && userAccountRepository.existsByEmail(dto.getEmail())) {
            throw new ResourceAlreadyExistsException(
                    messageSource.getMessage("user.email.already.used", new Object[]{dto.getEmail()}, Locale.FRENCH));
        }
        userAccountMapper.updateEntityFromDTO(dto, user);
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        return userAccountMapper.toDTO(userAccountRepository.save(user));
    }

    @CacheEvict(value = {"user", "users"}, allEntries = true)
    public void delete(Long id) {
        if (!userAccountRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    messageSource.getMessage("user.not.found", new Object[]{id}, Locale.FRENCH));
        }
        userAccountRepository.deleteById(id);
    }
}