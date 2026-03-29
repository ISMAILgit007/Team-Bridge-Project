package com.teambridge.teambridge_backend.controller;

import com.teambridge.teambridge_backend.dto.request.CommentaireCreateRequest;
import com.teambridge.teambridge_backend.dto.response.CommentaireDTO;
import com.teambridge.teambridge_backend.service.CommentaireService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/commentaires")
@RequiredArgsConstructor
@Tag(name = "Commentaires", description = "Gestion des commentaires sur les tâches")
public class CommentaireController {

    private final CommentaireService commentaireService;

    @GetMapping("/tache/{tacheId}")
    @Operation(summary = "Liste les commentaires d'une tâche")
    public ResponseEntity<List<CommentaireDTO>> getCommentairesByTache(@PathVariable Long tacheId) {
        return ResponseEntity.ok(commentaireService.findByTache(tacheId));
    }

    @PostMapping("/tache/{tacheId}")
    @Operation(summary = "Ajoute un commentaire à une tâche")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<CommentaireDTO> addCommentaire(
            @PathVariable Long tacheId,
            @Valid @RequestBody CommentaireCreateRequest request,
            @RequestParam Long auteurId) {
        CommentaireDTO createdCommentaire = commentaireService.addCommentaire(tacheId, auteurId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCommentaire);
    }

    @PostMapping("/{commentaireId}/repondre")
    @Operation(summary = "Répondre à un commentaire")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<CommentaireDTO> repondreCommentaire(
            @PathVariable Long commentaireId,
            @Valid @RequestBody CommentaireCreateRequest request,
            @RequestParam Long auteurId) {
        CommentaireDTO response = commentaireService.repondreCommentaire(commentaireId, auteurId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime un commentaire")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteCommentaire(@PathVariable Long id) {
        commentaireService.deleteCommentaire(id);
        return ResponseEntity.noContent().build();
    }
}