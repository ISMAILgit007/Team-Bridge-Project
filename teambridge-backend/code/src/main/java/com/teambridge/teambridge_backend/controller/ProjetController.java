package com.teambridge.teambridge_backend.controller;

import com.teambridge.teambridge_backend.dto.request.ProjetCreateRequest;
import com.teambridge.teambridge_backend.dto.request.ProjetUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.ProjetDTO;
import com.teambridge.teambridge_backend.dto.response.BudgetSuiviDTO;
import com.teambridge.teambridge_backend.dto.response.DashboardStatsDTO;
import com.teambridge.teambridge_backend.entity.StatutProjet;
import com.teambridge.teambridge_backend.service.ProjetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projets")
@RequiredArgsConstructor
@Tag(name = "Projets", description = "Gestion des projets")
public class ProjetController {

    private final ProjetService projetService;

    @GetMapping
    @Operation(summary = "Liste tous les projets")
    public ResponseEntity<List<ProjetDTO>> getAllProjets() {
        return ResponseEntity.ok(projetService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupère un projet par son ID")
    public ResponseEntity<ProjetDTO> getProjetById(@PathVariable Long id) {
        return ResponseEntity.ok(projetService.findById(id));
    }

    @GetMapping("/statut/{statut}")
    @Operation(summary = "Liste les projets par statut")
    public ResponseEntity<List<ProjetDTO>> getProjetsByStatut(@PathVariable StatutProjet statut) {
        return ResponseEntity.ok(projetService.findByStatut(statut));
    }

    @GetMapping("/responsable/{responsableId}")
    @Operation(summary = "Liste les projets d'un responsable")
    public ResponseEntity<List<ProjetDTO>> getProjetsByResponsable(@PathVariable Long responsableId) {
        return ResponseEntity.ok(projetService.findByResponsable(responsableId));
    }

    @GetMapping("/en-retard")
    @Operation(summary = "Liste les projets en retard")
    public ResponseEntity<List<ProjetDTO>> getLateProjects() {
        return ResponseEntity.ok(projetService.findLateProjects());
    }

    @PostMapping
    @Operation(summary = "Crée un nouveau projet")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ProjetDTO> createProjet(@Valid @RequestBody ProjetCreateRequest request) {
        ProjetDTO createdProjet = projetService.createProjet(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProjet);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifie un projet")
    public ResponseEntity<ProjetDTO> updateProjet(
            @PathVariable Long id,
            @Valid @RequestBody ProjetUpdateRequest request) {
        return ResponseEntity.ok(projetService.updateProjet(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime un projet")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteProjet(@PathVariable Long id) {
        projetService.deleteProjet(id);
        return ResponseEntity.noContent().build();
    }

    // Gestion des participants
    @PostMapping("/{projetId}/participants/{userId}")
    @Operation(summary = "Ajoute un participant au projet")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> addParticipant(
            @PathVariable Long projetId,
            @PathVariable Long userId) {
        projetService.addParticipant(projetId, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{projetId}/participants/{userId}")
    @Operation(summary = "Retire un participant du projet")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> removeParticipant(
            @PathVariable Long projetId,
            @PathVariable Long userId) {
        projetService.removeParticipant(projetId, userId);
        return ResponseEntity.noContent().build();
    }

    // Budget
    @GetMapping("/{id}/budget")
    @Operation(summary = "Suivi du budget du projet")
    public ResponseEntity<BudgetSuiviDTO> getBudgetSuivi(@PathVariable Long id) {
        return ResponseEntity.ok(projetService.getBudgetSuivi(id));
    }

    // Dashboard
    @GetMapping("/dashboard/stats")
    @Operation(summary = "Statistiques du tableau de bord")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats() {
        return ResponseEntity.ok(projetService.getDashboardStats());
    }
}