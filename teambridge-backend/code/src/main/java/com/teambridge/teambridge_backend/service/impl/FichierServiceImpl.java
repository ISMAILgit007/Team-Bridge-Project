package com.teambridge.teambridge_backend.service.impl;

import com.teambridge.teambridge_backend.dto.response.FichierDTO;
import com.teambridge.teambridge_backend.entity.*;
import com.teambridge.teambridge_backend.exception.*;
import com.teambridge.teambridge_backend.repository.*;
import com.teambridge.teambridge_backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FichierServiceImpl implements FichierService {

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    private final FichierRepository fichierRepository;
    private final ProjetRepository projetRepository;
    private final TacheRepository tacheRepository;
    private final UserRepository userRepository;
    private final HistoriqueService historiqueService;

    // Tailles maximales (en octets)
    private static final long MAX_FILE_SIZE = 10_000_000; // 10 MB
    private static final List<String> ALLOWED_MIME_TYPES = List.of(
            "image/jpeg", "image/png", "image/gif", "image/webp",
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain",
            "application/zip",
            "application/x-rar-compressed"
    );

    @Override
    @Transactional
    public FichierDTO uploadFichier(MultipartFile file, Long projetId, Long tacheId, Long userId) {
        // Vérifier l'utilisateur
        User uploader = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        // Vérifier que le fichier n'est pas vide
        if (file.isEmpty()) {
            throw new BusinessRuleException("Le fichier est vide", "EMPTY_FILE");
        }

        // Vérifier la taille
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessRuleException(
                    "Le fichier dépasse la taille maximale de 10MB. Taille actuelle: " +
                            formatFileSize(file.getSize()),
                    "FILE_TOO_LARGE"
            );
        }

        // Vérifier le type MIME
        String contentType = file.getContentType();
        if (contentType != null && !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new BusinessRuleException(
                    "Type de fichier non autorisé. Types autorisés: " + String.join(", ", ALLOWED_MIME_TYPES),
                    "INVALID_FILE_TYPE"
            );
        }

        // Vérifier les permissions (doit être membre du projet ou de la tâche)
        if (projetId != null) {
            Projet projet = projetRepository.findById(projetId)
                    .orElseThrow(() -> new ResourceNotFoundException("Projet", projetId));

            boolean isMember = projet.getParticipants().contains(uploader) ||
                    projet.getResponsable().getId().equals(userId);
            if (!isMember && uploader.getRole() != Role.ADMIN) {
                throw new ForbiddenException("Vous n'avez pas le droit d'uploader des fichiers sur ce projet");
            }
        }

        if (tacheId != null) {
            Tache tache = tacheRepository.findById(tacheId)
                    .orElseThrow(() -> new ResourceNotFoundException("Tâche", tacheId));

            Projet projet = tache.getProjet();
            boolean isMember = projet.getParticipants().contains(uploader) ||
                    projet.getResponsable().getId().equals(userId);
            if (!isMember && uploader.getRole() != Role.ADMIN) {
                throw new ForbiddenException("Vous n'avez pas le droit d'uploader des fichiers sur cette tâche");
            }
        }

        // Créer le répertoire si nécessaire
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            try {
                Files.createDirectories(uploadPath);
            } catch (IOException e) {
                throw new RuntimeException("Impossible de créer le répertoire d'upload: " + uploadDir, e);
            }
        }

        // Générer un nom de stockage unique
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String storageName = UUID.randomUUID().toString() + extension;

        // Ajouter un timestamp pour éviter les collisions
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        storageName = timestamp + "_" + storageName;

        // Sauvegarder le fichier
        Path filePath = uploadPath.resolve(storageName);
        try {
            Files.copy(file.getInputStream(), filePath);
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de la sauvegarde du fichier: " + e.getMessage(), e);
        }

        // Créer l'entité Fichier
        Fichier fichier = new Fichier();
        fichier.setNomOriginal(originalFilename);
        fichier.setNomStockage(storageName);
        fichier.setChemin(filePath.toString());
        fichier.setTypeMime(contentType);
        fichier.setTaille(file.getSize());
        fichier.setUploadPar(uploader);

        if (projetId != null) {
            Projet projet = projetRepository.findById(projetId).get();
            fichier.setProjet(projet);
        }

        if (tacheId != null) {
            Tache tache = tacheRepository.findById(tacheId).get();
            fichier.setTache(tache);
        }

        Fichier savedFichier = fichierRepository.save(fichier);

        // Enregistrer l'historique
        historiqueService.logAction(
                userId,
                TypeAction.CREATE,
                "Fichier",
                savedFichier.getId(),
                null,
                "Upload du fichier: " + originalFilename + " (" + formatFileSize(file.getSize()) + ")"
        );

        return convertToDTO(savedFichier);
    }

    @Override
    @Transactional
    public void deleteFichier(Long id, Long userId) {
        Fichier fichier = fichierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fichier", id));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        // Vérifier les permissions (seul l'uploader ou un admin peut supprimer)
        if (!fichier.getUploadPar().getId().equals(userId) && user.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Vous n'avez pas le droit de supprimer ce fichier");
        }

        // Supprimer le fichier physique
        try {
            Path filePath = Paths.get(fichier.getChemin());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log l'erreur mais continue avec la suppression logique
            System.err.println("Erreur lors de la suppression du fichier physique: " + e.getMessage());
        }

        fichierRepository.delete(fichier);

        historiqueService.logAction(
                userId,
                TypeAction.DELETE,
                "Fichier",
                id,
                null,
                "Suppression du fichier: " + fichier.getNomOriginal()
        );
    }

    @Override
    public FichierDTO findById(Long id) {
        return fichierRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Fichier", id));
    }

    @Override
    public List<FichierDTO> findByProjet(Long projetId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", projetId));

        return fichierRepository.findByProjet(projet).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FichierDTO> findByTache(Long tacheId) {
        Tache tache = tacheRepository.findById(tacheId)
                .orElseThrow(() -> new ResourceNotFoundException("Tâche", tacheId));

        return fichierRepository.findByTache(tache).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FichierDTO> findByUploader(Long userId) {
        User uploader = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        return fichierRepository.findByUploadPar(uploader).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Path getFichierPath(Long id) {
        Fichier fichier = fichierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fichier", id));

        Path path = Paths.get(fichier.getChemin());
        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("Le fichier physique n'existe plus sur le serveur");
        }

        return path;
    }

    @Override
    public Resource getFichierResource(Long id) {
        Path path = getFichierPath(id);
        try {
            Resource resource = new UrlResource(path.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("Le fichier n'est pas accessible");
            }
        } catch (IOException e) {
            throw new RuntimeException("Erreur lors de l'accès au fichier: " + e.getMessage(), e);
        }
    }

    // Méthodes utilitaires
    private String formatFileSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        return String.format("%.2f MB", size / (1024.0 * 1024.0));
    }

    private FichierDTO convertToDTO(Fichier fichier) {
        return FichierDTO.builder()
                .id(fichier.getId())
                .nomOriginal(fichier.getNomOriginal())
                .typeMime(fichier.getTypeMime())
                .taille(fichier.getTaille())
                .tailleLisible(formatFileSize(fichier.getTaille()))
                .dateUpload(fichier.getDateUpload())
                .uploadParId(fichier.getUploadPar() != null ? fichier.getUploadPar().getId() : null)
                .uploadParNom(fichier.getUploadPar() != null ?
                        fichier.getUploadPar().getNom() + " " + fichier.getUploadPar().getPrenom() : null)
                .projetId(fichier.getProjet() != null ? fichier.getProjet().getId() : null)
                .projetNom(fichier.getProjet() != null ? fichier.getProjet().getNom() : null)
                .tacheId(fichier.getTache() != null ? fichier.getTache().getId() : null)
                .tacheTitre(fichier.getTache() != null ? fichier.getTache().getTitre() : null)
                .build();
    }
}