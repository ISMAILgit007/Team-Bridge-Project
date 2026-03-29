package com.teambridge.teambridge_backend.service;

import com.teambridge.teambridge_backend.dto.request.TacheCreateRequest;
import com.teambridge.teambridge_backend.dto.request.TacheUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.TacheDTO;
import com.teambridge.teambridge_backend.dto.response.UserDTO;
import com.teambridge.teambridge_backend.entity.StatutTache;

import java.util.List;

public interface TacheService {

    // CRUD de base
    TacheDTO createTache(TacheCreateRequest request);
    TacheDTO updateTache(Long id, TacheUpdateRequest request);
    void deleteTache(Long id);
    TacheDTO findById(Long id);
    List<TacheDTO> findAll();

    // Recherches
    List<TacheDTO> findByProjet(Long projetId);
    List<TacheDTO> findByAssigne(Long assigneId);
    List<TacheDTO> findLateTasks();

    // Gestion du statut
    TacheDTO changeStatut(Long id, StatutTache nouveauStatut);

    // Suggestions
    List<UserDTO> suggestAssignees(Long tacheId);
}