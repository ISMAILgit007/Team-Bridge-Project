package com.teambridge.teambridge_backend.controller;

import com.teambridge.teambridge_backend.dto.request.CompetenceCreateRequest;
import com.teambridge.teambridge_backend.dto.request.CompetenceUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.CompetenceDTO;
import com.teambridge.teambridge_backend.dto.response.UserDTO;
import com.teambridge.teambridge_backend.dto.response.CategorieStatDTO;
import com.teambridge.teambridge_backend.entity.NiveauCompetence;
import com.teambridge.teambridge_backend.service.CompetenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/competences")
@RequiredArgsConstructor
@Tag(name = "Compétences", description = "Gestion des compétences")
public class CompetenceController {

    private final CompetenceService competenceService;

    @GetMapping
    @Operation(summary = "Liste toutes les compétences")
    public ResponseEntity<List<CompetenceDTO>> getAllCompetences() {
        return ResponseEntity.ok(competenceService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupère une compétence par son ID")
    public ResponseEntity<CompetenceDTO> getCompetenceById(@PathVariable Long id) {
        return ResponseEntity.ok(competenceService.findById(id));
    }

    @GetMapping("/nom/{nom}")
    @Operation(summary = "Récupère une compétence par son nom")
    public ResponseEntity<CompetenceDTO> getCompetenceByNom(@PathVariable String nom) {
        return ResponseEntity.ok(competenceService.findByNom(nom));
    }

    @GetMapping("/categorie/{categorie}")
    @Operation(summary = "Liste les compétences par catégorie")
    public ResponseEntity<List<CompetenceDTO>> getCompetencesByCategorie(@PathVariable String categorie) {
        return ResponseEntity.ok(competenceService.findByCategorie(categorie));
    }

    @GetMapping("/disponibles")
    @Operation(summary = "Liste les compétences non encore attribuées")
    public ResponseEntity<List<CompetenceDTO>> getCompetencesDisponibles() {
        return ResponseEntity.ok(competenceService.getCompetencesDisponibles());
    }

    @GetMapping("/stats/categories")
    @Operation(summary = "Statistiques des compétences par catégorie")
    public ResponseEntity<List<CategorieStatDTO>> getStatsByCategorie() {
        return ResponseEntity.ok(competenceService.getStatsByCategorie());
    }

    @PostMapping
    @Operation(summary = "Crée une nouvelle compétence")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<CompetenceDTO> createCompetence(@Valid @RequestBody CompetenceCreateRequest request) {
        CompetenceDTO createdCompetence = competenceService.createCompetence(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCompetence);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifie une compétence")
    public ResponseEntity<CompetenceDTO> updateCompetence(
            @PathVariable Long id,
            @Valid @RequestBody CompetenceUpdateRequest request) {
        return ResponseEntity.ok(competenceService.updateCompetence(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime une compétence")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteCompetence(@PathVariable Long id) {
        competenceService.deleteCompetence(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/utilisateurs")
    @Operation(summary = "Liste les utilisateurs possédant une compétence")
    public ResponseEntity<List<UserDTO>> getUsersByCompetence(
            @PathVariable Long id,
            @RequestParam(defaultValue = "DEBUTANT") NiveauCompetence niveauMin) {
        return ResponseEntity.ok(competenceService.findUsersByCompetence(id, niveauMin));
    }

    @GetMapping("/recommandations/{userId}")
    @Operation(summary = "Recommande des compétences à un utilisateur")
    public ResponseEntity<List<CompetenceDTO>> getCompetencesRecommandees(@PathVariable Long userId) {
        return ResponseEntity.ok(competenceService.getCompetencesRecommandees(userId));
    }
}