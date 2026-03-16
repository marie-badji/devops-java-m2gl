package com.groupeisi.company.achatenlignems.controller;


import com.groupeisi.company.achatenlignems.dto.AchatsDTO;
import com.groupeisi.company.achatenlignems.service.AchatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/achats")
@RequiredArgsConstructor
@Tag(name = "Achats", description = "Gestion des achats")
public class AchatsController {

    private final AchatsService achatsService;

    @GetMapping
    @Operation(summary = "Récupérer tous les achats")
    public ResponseEntity<List<AchatsDTO>> findAll() {
        return ResponseEntity.ok(achatsService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un achat par son ID")
    public ResponseEntity<AchatsDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(achatsService.findById(id));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Récupérer les achats d'un utilisateur")
    public ResponseEntity<List<AchatsDTO>> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(achatsService.findByUserId(userId));
    }

    @GetMapping("/produit/{productId}")
    @Operation(summary = "Récupérer les achats d'un produit")
    public ResponseEntity<List<AchatsDTO>> findByProductId(@PathVariable Long productId) {
        return ResponseEntity.ok(achatsService.findByProductId(productId));
    }

    @GetMapping("/periode")
    @Operation(summary = "Récupérer les achats entre deux dates")
    public ResponseEntity<List<AchatsDTO>> findByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date end) {
        return ResponseEntity.ok(achatsService.findByDateRange(start, end));
    }

    @PostMapping
    @Operation(summary = "Créer un nouvel achat")
    public ResponseEntity<AchatsDTO> create(@Valid @RequestBody AchatsDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(achatsService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un achat")
    public ResponseEntity<AchatsDTO> update(@PathVariable Long id, @Valid @RequestBody AchatsDTO dto) {
        return ResponseEntity.ok(achatsService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un achat")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        achatsService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
