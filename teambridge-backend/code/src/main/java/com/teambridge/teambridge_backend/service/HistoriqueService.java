package com.teambridge.teambridge_backend.service;

import com.teambridge.teambridge_backend.entity.TypeAction;
import com.teambridge.teambridge_backend.dto.response.HistoriqueActionDTO;

import java.util.List;

public interface HistoriqueService {

    // Journalisation
    void logAction(Long utilisateurId, TypeAction action, String entite,
                   Long entiteId, String anciennesValeurs, String nouvellesValeurs);

    // Consultations
    List<HistoriqueActionDTO> getHistoriqueByEntite(String entite, Long entiteId);
    List<HistoriqueActionDTO> getHistoriqueByUtilisateur(Long utilisateurId);
    List<HistoriqueActionDTO> getHistoriqueByAction(TypeAction action);
    List<HistoriqueActionDTO> getHistoriqueRecents(int limit);
    List<HistoriqueActionDTO> getHistoriqueByPeriode(LocalDateTime debut, LocalDateTime fin);

    // Statistiques
    HistoriqueStatsDTO getHistoriqueStats();
}