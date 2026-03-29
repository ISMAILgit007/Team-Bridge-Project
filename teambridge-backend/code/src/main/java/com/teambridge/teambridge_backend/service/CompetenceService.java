package com.teambridge.teambridge_backend.service;

import com.teambridge.teambridge_backend.dto.request.CompetenceCreateRequest;
import com.teambridge.teambridge_backend.dto.request.CompetenceUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.CompetenceDTO;
import com.teambridge.teambridge_backend.dto.response.UserDTO;
import com.teambridge.teambridge_backend.dto.response.CategorieStatDTO;
import com.teambridge.teambridge_backend.entity.NiveauCompetence;

import java.util.List;

public interface CompetenceService {

    // CRUD de base
    CompetenceDTO createCompetence(CompetenceCreateRequest request);
    CompetenceDTO updateCompetence(Long id, CompetenceUpdateRequest request);
    void deleteCompetence(Long id);
    CompetenceDTO findById(Long id);
    CompetenceDTO findByNom(String nom);
    List<CompetenceDTO> findAll();

    // Recherches
    List<CompetenceDTO> findByCategorie(String categorie);
    List<CompetenceDTO> getCompetencesDisponibles();
    List<CategorieStatDTO> getStatsByCategorie();

    // Relations avec utilisateurs
    List<UserDTO> findUsersByCompetence(Long competenceId, NiveauCompetence niveauMin);
    List<CompetenceDTO> getCompetencesRecommandees(Long userId);
}