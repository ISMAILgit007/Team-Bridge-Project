package com.teambridge.teambridge_backend.service;

import com.teambridge.teambridge_backend.dto.request.EquipeCreateRequest;
import com.teambridge.teambridge_backend.dto.request.EquipeUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.EquipeDTO;
import com.teambridge.teambridge_backend.dto.response.MembreEquipeDTO;
import com.teambridge.teambridge_backend.dto.response.EquipeStatsDTO;

import java.util.List;

public interface EquipeService {

    // CRUD de base
    EquipeDTO createEquipe(EquipeCreateRequest request);
    EquipeDTO updateEquipe(Long id, EquipeUpdateRequest request);
    void deleteEquipe(Long id);
    EquipeDTO findById(Long id);
    List<EquipeDTO> findAll();

    // Gestion des membres
    void addMembre(Long equipeId, Long userId);
    void removeMembre(Long equipeId, Long userId);
    void setChef(Long equipeId, Long userId);
    List<MembreEquipeDTO> getMembres(Long equipeId);

    // Recherches
    List<EquipeDTO> findByChef(Long chefId);
    List<EquipeDTO> findByMembre(Long userId);
    List<EquipeDTO> findByDepartement(String departement);
    List<EquipeDTO> findEquipesSansChef();

    // Statistiques
    EquipeStatsDTO getEquipeStats(Long equipeId);
}