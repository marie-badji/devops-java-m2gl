package com.groupeisi.company.achatenlignems.controller;

import com.groupeisi.company.achatenlignems.dto.ProduitsDTO;
import com.groupeisi.company.achatenlignems.service.ProduitsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
@RequiredArgsConstructor
@Tag(name = "Produits", description = "Gestion des produits")
public class ProduitsController {

    private final ProduitsService produitsService;

    @GetMapping
    @Operation(summary = "Récupérer tous les produits")
    public ResponseEntity<List<ProduitsDTO>> findAll() {
        return ResponseEntity.ok(produitsService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un produit par son ID")
    public ResponseEntity<ProduitsDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(produitsService.findById(id));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Récupérer les produits d'un utilisateur")
    public ResponseEntity<List<ProduitsDTO>> findByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(produitsService.findByUserId(userId));
    }

    @GetMapping("/search")
    @Operation(summary = "Rechercher des produits par nom")
    public ResponseEntity<List<ProduitsDTO>> searchByName(@RequestParam String name) {
        return ResponseEntity.ok(produitsService.searchByName(name));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau produit")
    public ResponseEntity<ProduitsDTO> create(@Valid @RequestBody ProduitsDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(produitsService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un produit")
    public ResponseEntity<ProduitsDTO> update(@PathVariable Long id, @Valid @RequestBody ProduitsDTO dto) {
        return ResponseEntity.ok(produitsService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un produit")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        produitsService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
