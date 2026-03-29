package com.teambridge.teambridge_backend.controller;

import com.teambridge.teambridge_backend.dto.response.FichierDTO;
import com.teambridge.teambridge_backend.service.FichierService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api/fichiers")
@RequiredArgsConstructor
@Tag(name = "Fichiers", description = "Gestion des fichiers joints")
public class FichierController {

    private final FichierService fichierService;

    @GetMapping("/projet/{projetId}")
    @Operation(summary = "Liste les fichiers d'un projet")
    public ResponseEntity<List<FichierDTO>> getFichiersByProjet(@PathVariable Long projetId) {
        return ResponseEntity.ok(fichierService.findByProjet(projetId));
    }

    @GetMapping("/tache/{tacheId}")
    @Operation(summary = "Liste les fichiers d'une tâche")
    public ResponseEntity<List<FichierDTO>> getFichiersByTache(@PathVariable Long tacheId) {
        return ResponseEntity.ok(fichierService.findByTache(tacheId));
    }

    @GetMapping("/uploader/{userId}")
    @Operation(summary = "Liste les fichiers uploadés par un utilisateur")
    public ResponseEntity<List<FichierDTO>> getFichiersByUploader(@PathVariable Long userId) {
        return ResponseEntity.ok(fichierService.findByUploader(userId));
    }

    @PostMapping("/upload")
    @Operation(summary = "Upload un fichier")
    public ResponseEntity<FichierDTO> uploadFichier(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) Long projetId,
            @RequestParam(required = false) Long tacheId,
            @RequestParam Long userId) {
        FichierDTO uploadedFile = fichierService.uploadFichier(file, projetId, tacheId, userId);
        return ResponseEntity.ok(uploadedFile);
    }

    @GetMapping("/download/{id}")
    @Operation(summary = "Télécharge un fichier")
    public ResponseEntity<Resource> downloadFichier(@PathVariable Long id) throws MalformedURLException {
        Path filePath = fichierService.getFichierPath(id);
        FichierDTO fichier = fichierService.findById(id);

        Resource resource = new UrlResource(filePath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(fichier.getTypeMime()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fichier.getNomOriginal() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime un fichier")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteFichier(@PathVariable Long id, @RequestParam Long userId) {
        fichierService.deleteFichier(id, userId);
        return ResponseEntity.noContent().build();
    }
}