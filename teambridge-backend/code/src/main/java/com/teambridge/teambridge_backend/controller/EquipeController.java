package com.teambridge.teambridge_backend.controller;

import com.teambridge.teambridge_backend.dto.request.EquipeCreateRequest;
import com.teambridge.teambridge_backend.dto.request.EquipeUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.EquipeDTO;
import com.teambridge.teambridge_backend.dto.response.MembreEquipeDTO;
import com.teambridge.teambridge_backend.dto.response.EquipeStatsDTO;
import com.teambridge.teambridge_backend.service.EquipeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipes")
@RequiredArgsConstructor
@Tag(name = "Équipes", description = "Gestion des équipes")
public class EquipeController {

    private final EquipeService equipeService;

    @GetMapping
    @Operation(summary = "Liste toutes les équipes")
    public ResponseEntity<List<EquipeDTO>> getAllEquipes() {
        return ResponseEntity.ok(equipeService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupère une équipe par son ID")
    public ResponseEntity<EquipeDTO> getEquipeById(@PathVariable Long id) {
        return ResponseEntity.ok(equipeService.findById(id));
    }

    @GetMapping("/chef/{chefId}")
    @Operation(summary = "Liste les équipes d'un chef")
    public ResponseEntity<List<EquipeDTO>> getEquipesByChef(@PathVariable Long chefId) {
        return ResponseEntity.ok(equipeService.findByChef(chefId));
    }

    @GetMapping("/membre/{userId}")
    @Operation(summary = "Liste les équipes d'un membre")
    public ResponseEntity<List<EquipeDTO>> getEquipesByMembre(@PathVariable Long userId) {
        return ResponseEntity.ok(equipeService.findByMembre(userId));
    }

    @GetMapping("/sans-chef")
    @Operation(summary = "Liste les équipes sans chef")
    public ResponseEntity<List<EquipeDTO>> getEquipesSansChef() {
        return ResponseEntity.ok(equipeService.findEquipesSansChef());
    }

    @PostMapping
    @Operation(summary = "Crée une nouvelle équipe")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<EquipeDTO> createEquipe(@Valid @RequestBody EquipeCreateRequest request) {
        EquipeDTO createdEquipe = equipeService.createEquipe(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEquipe);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifie une équipe")
    public ResponseEntity<EquipeDTO> updateEquipe(
            @PathVariable Long id,
            @Valid @RequestBody EquipeUpdateRequest request) {
        return ResponseEntity.ok(equipeService.updateEquipe(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime une équipe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
        return ResponseEntity.noContent().build();
    }

    // Gestion des membres
    @GetMapping("/{equipeId}/membres")
    @Operation(summary = "Liste les membres d'une équipe")
    public ResponseEntity<List<MembreEquipeDTO>> getMembres(@PathVariable Long equipeId) {
        return ResponseEntity.ok(equipeService.getMembres(equipeId));
    }

    @PostMapping("/{equipeId}/membres/{userId}")
    @Operation(summary = "Ajoute un membre à l'équipe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> addMembre(
            @PathVariable Long equipeId,
            @PathVariable Long userId) {
        equipeService.addMembre(equipeId, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{equipeId}/membres/{userId}")
    @Operation(summary = "Retire un membre de l'équipe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> removeMembre(
            @PathVariable Long equipeId,
            @PathVariable Long userId) {
        equipeService.removeMembre(equipeId, userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{equipeId}/chef/{userId}")
    @Operation(summary = "Définit le chef de l'équipe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> setChef(
            @PathVariable Long equipeId,
            @PathVariable Long userId) {
        equipeService.setChef(equipeId, userId);
        return ResponseEntity.noContent().build();
    }

    // Statistiques
    @GetMapping("/{id}/stats")
    @Operation(summary = "Statistiques d'une équipe")
    public ResponseEntity<EquipeStatsDTO> getEquipeStats(@PathVariable Long id) {
        return ResponseEntity.ok(equipeService.getEquipeStats(id));
    }
}