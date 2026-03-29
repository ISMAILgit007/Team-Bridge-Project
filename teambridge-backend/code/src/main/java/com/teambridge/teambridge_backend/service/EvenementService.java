package com.teambridge.teambridge_backend.service;

import com.teambridge.teambridge_backend.dto.request.EvenementCreateRequest;
import com.teambridge.teambridge_backend.dto.request.EvenementUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.EvenementDTO;
import com.teambridge.teambridge_backend.dto.response.EvenementStatsDTO;

import java.time.LocalDateTime;
import java.util.List;

public interface EvenementService {

    // CRUD de base
    EvenementDTO createEvenement(EvenementCreateRequest request);
    EvenementDTO updateEvenement(Long id, EvenementUpdateRequest request);
    void deleteEvenement(Long id);
    EvenementDTO findById(Long id);
    List<EvenementDTO> findAll();

    // Recherches
    List<EvenementDTO> findProchainsEvenements();
    List<EvenementDTO> findEvenementsByProjet(Long projetId);
    List<EvenementDTO> findEvenementsByParticipant(Long userId);
    List<EvenementDTO> findEvenementsEntreDates(LocalDateTime debut, LocalDateTime fin);

    // Gestion des participants
    void inscrireParticipant(Long evenementId, Long userId);
    void desinscrireParticipant(Long evenementId, Long userId);

    // Statistiques
    EvenementStatsDTO getEvenementStats();
}