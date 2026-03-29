package com.teambridge.teambridge_backend.controller;

import com.teambridge.teambridge_backend.dto.request.EvenementCreateRequest;
import com.teambridge.teambridge_backend.dto.request.EvenementUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.EvenementDTO;
import com.teambridge.teambridge_backend.dto.response.EvenementStatsDTO;
import com.teambridge.teambridge_backend.service.EvenementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/evenements")
@RequiredArgsConstructor
@Tag(name = "Événements", description = "Gestion des événements (réunions, formations, manifestations)")
public class EvenementController {

    private final EvenementService evenementService;

    @GetMapping
    @Operation(summary = "Liste tous les événements")
    public ResponseEntity<List<EvenementDTO>> getAllEvenements() {
        return ResponseEntity.ok(evenementService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupère un événement par son ID")
    public ResponseEntity<EvenementDTO> getEvenementById(@PathVariable Long id) {
        return ResponseEntity.ok(evenementService.findById(id));
    }

    @GetMapping("/prochains")
    @Operation(summary = "Liste les prochains événements")
    public ResponseEntity<List<EvenementDTO>> getProchainsEvenements() {
        return ResponseEntity.ok(evenementService.findProchainsEvenements());
    }

    @GetMapping("/projet/{projetId}")
    @Operation(summary = "Liste les événements d'un projet")
    public ResponseEntity<List<EvenementDTO>> getEvenementsByProjet(@PathVariable Long projetId) {
        return ResponseEntity.ok(evenementService.findEvenementsByProjet(projetId));
    }

    @GetMapping("/participant/{userId}")
    @Operation(summary = "Liste les événements d'un participant")
    public ResponseEntity<List<EvenementDTO>> getEvenementsByParticipant(@PathVariable Long userId) {
        return ResponseEntity.ok(evenementService.findEvenementsByParticipant(userId));
    }

    @GetMapping("/periode")
    @Operation(summary = "Liste les événements entre deux dates")
    public ResponseEntity<List<EvenementDTO>> getEvenementsEntreDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(evenementService.findEvenementsEntreDates(debut, fin));
    }

    @GetMapping("/stats")
    @Operation(summary = "Statistiques des événements")
    public ResponseEntity<EvenementStatsDTO> getEvenementStats() {
        return ResponseEntity.ok(evenementService.getEvenementStats());
    }

    @PostMapping
    @Operation(summary = "Crée un nouvel événement")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<EvenementDTO> createEvenement(@Valid @RequestBody EvenementCreateRequest request) {
        EvenementDTO createdEvenement = evenementService.createEvenement(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdEvenement);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifie un événement")
    public ResponseEntity<EvenementDTO> updateEvenement(
            @PathVariable Long id,
            @Valid @RequestBody EvenementUpdateRequest request) {
        return ResponseEntity.ok(evenementService.updateEvenement(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime un événement")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteEvenement(@PathVariable Long id) {
        evenementService.deleteEvenement(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{evenementId}/inscription/{userId}")
    @Operation(summary = "Inscrit un utilisateur à un événement")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> inscrireParticipant(
            @PathVariable Long evenementId,
            @PathVariable Long userId) {
        evenementService.inscrireParticipant(evenementId, userId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{evenementId}/desinscription/{userId}")
    @Operation(summary = "Désinscrit un utilisateur d'un événement")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> desinscrireParticipant(
            @PathVariable Long evenementId,
            @PathVariable Long userId) {
        evenementService.desinscrireParticipant(evenementId, userId);
        return ResponseEntity.noContent().build();
    }
}