package com.teambridge.teambridge_backend.service;

import com.teambridge.teambridge_backend.dto.request.ProjetCreateRequest;
import com.teambridge.teambridge_backend.dto.request.ProjetUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.ProjetDTO;
import com.teambridge.teambridge_backend.dto.response.BudgetSuiviDTO;
import com.teambridge.teambridge_backend.dto.response.DashboardStatsDTO;
import com.teambridge.teambridge_backend.entity.StatutProjet;

import java.util.List;

public interface ProjetService {

    // CRUD de base
    ProjetDTO createProjet(ProjetCreateRequest request);
    ProjetDTO updateProjet(Long id, ProjetUpdateRequest request);
    void deleteProjet(Long id);
    ProjetDTO findById(Long id);
    List<ProjetDTO> findAll();

    // Recherches
    List<ProjetDTO> findByResponsable(Long responsableId);
    List<ProjetDTO> findByStatut(StatutProjet statut);
    List<ProjetDTO> findLateProjects();

    // Gestion des participants
    void addParticipant(Long projetId, Long userId);
    void removeParticipant(Long projetId, Long userId);

    // Budget et statistiques
    BudgetSuiviDTO getBudgetSuivi(Long projetId);
    DashboardStatsDTO getDashboardStats();
}