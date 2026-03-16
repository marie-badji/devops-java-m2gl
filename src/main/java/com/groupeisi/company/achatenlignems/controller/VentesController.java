package com.groupeisi.company.achatenlignems.controller;


import com.groupeisi.company.achatenlignems.dto.VentesDTO;
import com.groupeisi.company.achatenlignems.service.VentesService;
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
@RequestMapping("/api/ventes")
@RequiredArgsConstructor
@Tag(name = "Ventes", description = "Gestion des ventes")
public class VentesController {

    private final VentesService ventesService;

    @GetMapping
    @Operation(summary = "Récupérer toutes les ventes")
    public ResponseEntity<List<VentesDTO>> findAll() {
        return ResponseEntity.ok(ventesService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une vente par son ID")
    public ResponseEntity<VentesDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ventesService.findById(id));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Récupérer les ventes d'un utilisateur")
    public ResponseEntity<List<VentesDTO>> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(ventesService.findByUserId(userId));
    }

    @GetMapping("/produit/{productId}")
    @Operation(summary = "Récupérer les ventes d'un produit")
    public ResponseEntity<List<VentesDTO>> findByProductId(@PathVariable Long productId) {
        return ResponseEntity.ok(ventesService.findByProductId(productId));
    }

    @GetMapping("/periode")
    @Operation(summary = "Récupérer les ventes entre deux dates")
    public ResponseEntity<List<VentesDTO>> findByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date start,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date end) {
        return ResponseEntity.ok(ventesService.findByDateRange(start, end));
    }

    @PostMapping
    @Operation(summary = "Créer une nouvelle vente")
    public ResponseEntity<VentesDTO> create(@Valid @RequestBody VentesDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventesService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour une vente")
    public ResponseEntity<VentesDTO> update(@PathVariable Long id, @Valid @RequestBody VentesDTO dto) {
        return ResponseEntity.ok(ventesService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une vente")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ventesService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
