package com.teambridge.teambridge_backend.controller;

import com.teambridge.teambridge_backend.dto.response.HistoriqueActionDTO;
import com.teambridge.teambridge_backend.dto.response.HistoriqueStatsDTO;
import com.teambridge.teambridge_backend.entity.TypeAction;
import com.teambridge.teambridge_backend.service.HistoriqueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/historique")
@RequiredArgsConstructor
@Tag(name = "Historique", description = "Consultation de l'historique des actions")
@PreAuthorize("hasRole('ADMIN')") // Seul l'admin peut voir l'historique
public class HistoriqueController {

    private final HistoriqueService historiqueService;

    @GetMapping("/entite/{entite}/{entiteId}")
    @Operation(summary = "Historique par entité")
    public ResponseEntity<List<HistoriqueActionDTO>> getHistoriqueByEntite(
            @PathVariable String entite,
            @PathVariable Long entiteId) {
        return ResponseEntity.ok(historiqueService.getHistoriqueByEntite(entite, entiteId));
    }

    @GetMapping("/utilisateur/{utilisateurId}")
    @Operation(summary = "Historique par utilisateur")
    public ResponseEntity<List<HistoriqueActionDTO>> getHistoriqueByUtilisateur(
            @PathVariable Long utilisateurId) {
        return ResponseEntity.ok(historiqueService.getHistoriqueByUtilisateur(utilisateurId));
    }

    @GetMapping("/action/{action}")
    @Operation(summary = "Historique par type d'action")
    public ResponseEntity<List<HistoriqueActionDTO>> getHistoriqueByAction(
            @PathVariable TypeAction action) {
        return ResponseEntity.ok(historiqueService.getHistoriqueByAction(action));
    }

    @GetMapping("/recents")
    @Operation(summary = "Historique récent")
    public ResponseEntity<List<HistoriqueActionDTO>> getHistoriqueRecents(
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(historiqueService.getHistoriqueRecents(limit));
    }

    @GetMapping("/periode")
    @Operation(summary = "Historique par période")
    public ResponseEntity<List<HistoriqueActionDTO>> getHistoriqueByPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(historiqueService.getHistoriqueByPeriode(debut, fin));
    }

    @GetMapping("/stats")
    @Operation(summary = "Statistiques de l'historique")
    public ResponseEntity<HistoriqueStatsDTO> getHistoriqueStats() {
        return ResponseEntity.ok(historiqueService.getHistoriqueStats());
    }
}