package com.teambridge.teambridge_backend.service;

import com.teambridge.teambridge_backend.dto.response.FichierDTO;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.List;

public interface FichierService {

    // Upload et gestion des fichiers
    FichierDTO uploadFichier(MultipartFile file, Long projetId, Long tacheId, Long userId);
    void deleteFichier(Long id, Long userId);
    FichierDTO findById(Long id);

    // Recherches
    List<FichierDTO> findByProjet(Long projetId);
    List<FichierDTO> findByTache(Long tacheId);
    List<FichierDTO> findByUploader(Long userId);

    // Téléchargement
    Path getFichierPath(Long id);
    Resource getFichierResource(Long id);
}