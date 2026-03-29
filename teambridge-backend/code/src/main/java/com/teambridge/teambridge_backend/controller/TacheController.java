package com.teambridge.teambridge_backend.controller;

import com.teambridge.teambridge_backend.dto.request.TacheCreateRequest;
import com.teambridge.teambridge_backend.dto.request.TacheUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.TacheDTO;
import com.teambridge.teambridge_backend.dto.response.UserDTO;
import com.teambridge.teambridge_backend.entity.StatutTache;
import com.teambridge.teambridge_backend.service.TacheService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/taches")
@RequiredArgsConstructor
@Tag(name = "Tâches", description = "Gestion des tâches")
public class TacheController {

    private final TacheService tacheService;

    @GetMapping
    @Operation(summary = "Liste toutes les tâches")
    public ResponseEntity<List<TacheDTO>> getAllTaches() {
        return ResponseEntity.ok(tacheService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupère une tâche par son ID")
    public ResponseEntity<TacheDTO> getTacheById(@PathVariable Long id) {
        return ResponseEntity.ok(tacheService.findById(id));
    }

    @GetMapping("/projet/{projetId}")
    @Operation(summary = "Liste les tâches d'un projet")
    public ResponseEntity<List<TacheDTO>> getTachesByProjet(@PathVariable Long projetId) {
        return ResponseEntity.ok(tacheService.findByProjet(projetId));
    }

    @GetMapping("/assigne/{assigneId}")
    @Operation(summary = "Liste les tâches assignées à un utilisateur")
    public ResponseEntity<List<TacheDTO>> getTachesByAssigne(@PathVariable Long assigneId) {
        return ResponseEntity.ok(tacheService.findByAssigne(assigneId));
    }

    @GetMapping("/en-retard")
    @Operation(summary = "Liste les tâches en retard")
    public ResponseEntity<List<TacheDTO>> getLateTasks() {
        return ResponseEntity.ok(tacheService.findLateTasks());
    }

    @PostMapping
    @Operation(summary = "Crée une nouvelle tâche")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<TacheDTO> createTache(@Valid @RequestBody TacheCreateRequest request) {
        TacheDTO createdTache = tacheService.createTache(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTache);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifie une tâche")
    public ResponseEntity<TacheDTO> updateTache(
            @PathVariable Long id,
            @Valid @RequestBody TacheUpdateRequest request) {
        return ResponseEntity.ok(tacheService.updateTache(id, request));
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Change le statut d'une tâche")
    public ResponseEntity<TacheDTO> changeStatut(
            @PathVariable Long id,
            @RequestParam StatutTache nouveauStatut) {
        return ResponseEntity.ok(tacheService.changeStatut(id, nouveauStatut));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime une tâche")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteTache(@PathVariable Long id) {
        tacheService.deleteTache(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/suggestions")
    @Operation(summary = "Suggère des assignés pour une tâche")
    public ResponseEntity<List<UserDTO>> suggestAssignees(@PathVariable Long id) {
        return ResponseEntity.ok(tacheService.suggestAssignees(id));
    }
}