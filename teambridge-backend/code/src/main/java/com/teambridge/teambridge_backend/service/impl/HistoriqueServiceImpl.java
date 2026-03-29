package com.teambridge.teambridge_backend.service.impl;

import com.teambridge.teambridge_backend.dto.response.HistoriqueActionDTO;
import com.teambridge.teambridge_backend.dto.response.HistoriqueStatsDTO;
import com.teambridge.teambridge_backend.entity.*;
import com.teambridge.teambridge_backend.repository.*;
import com.teambridge.teambridge_backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HistoriqueServiceImpl implements HistoriqueService {

    private final HistoriqueActionRepository historiqueRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void logAction(Long utilisateurId, TypeAction action, String entite,
                          Long entiteId, String anciennesValeurs, String nouvellesValeurs) {

        HistoriqueAction historique = new HistoriqueAction();

        if (utilisateurId != null) {
            User utilisateur = userRepository.findById(utilisateurId).orElse(null);
            historique.setUtilisateur(utilisateur);
        }

        historique.setAction(action.name());
        historique.setEntite(entite);
        historique.setEntiteId(entiteId);
        historique.setAnciennesValeurs(anciennesValeurs);
        historique.setNouvellesValeurs(nouvellesValeurs);
        historique.setDateAction(LocalDateTime.now());

        // Optionnel: récupérer l'IP depuis le contexte de requête
        // historique.setIpAdresse(getCurrentIpAddress());

        historiqueRepository.save(historique);
    }

    @Override
    public List<HistoriqueActionDTO> getHistoriqueByEntite(String entite, Long entiteId) {
        return historiqueRepository.findByEntiteAndEntiteIdOrderByDateActionDesc(entite, entiteId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<HistoriqueActionDTO> getHistoriqueByUtilisateur(Long utilisateurId) {
        User utilisateur = userRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", utilisateurId));

        return historiqueRepository.findByUtilisateurOrderByDateActionDesc(utilisateur).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<HistoriqueActionDTO> getHistoriqueByAction(TypeAction action) {
        return historiqueRepository.findByActionOrderByDateActionDesc(action.name()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<HistoriqueActionDTO> getHistoriqueRecents(int limit) {
        return historiqueRepository.findTopNByOrderByDateActionDesc(limit).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<HistoriqueActionDTO> getHistoriqueByPeriode(LocalDateTime debut, LocalDateTime fin) {
        if (debut.isAfter(fin)) {
            throw new BusinessRuleException("La date de début ne peut pas être après la date de fin", "INVALID_DATES");
        }

        return historiqueRepository.findByDateActionBetweenOrderByDateActionDesc(debut, fin).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public HistoriqueStatsDTO getHistoriqueStats() {
        List<HistoriqueAction> tousHistoriques = historiqueRepository.findAll();

        // Nombre d'actions par type
        Map<String, Long> actionsParType = tousHistoriques.stream()
                .collect(Collectors.groupingBy(
                        h -> h.getAction(),
                        Collectors.counting()
                ));

        // Nombre d'actions par entité
        Map<String, Long> actionsParEntite = tousHistoriques.stream()
                .collect(Collectors.groupingBy(
                        h -> h.getEntite(),
                        Collectors.counting()
                ));

        // Nombre d'actions par utilisateur (top 10)
        Map<String, Long> actionsParUtilisateur = tousHistoriques.stream()
                .filter(h -> h.getUtilisateur() != null)
                .collect(Collectors.groupingBy(
                        h -> h.getUtilisateur().getEmail(),
                        Collectors.counting()
                ));

        // Actions des 30 derniers jours
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        long actionsLast30Days = tousHistoriques.stream()
                .filter(h -> h.getDateAction().isAfter(thirtyDaysAgo))
                .count();

        // Actions aujourd'hui
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        long actionsToday = tousHistoriques.stream()
                .filter(h -> h.getDateAction().isAfter(startOfDay))
                .count();

        return HistoriqueStatsDTO.builder()
                .totalActions(tousHistoriques.size())
                .actionsLast30Days((int) actionsLast30Days)
                .actionsToday((int) actionsToday)
                .actionsParType(actionsParType)
                .actionsParEntite(actionsParEntite)
                .topUtilisateurs(actionsParUtilisateur.entrySet().stream()
                        .limit(10)
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)))
                .build();
    }

    private HistoriqueActionDTO convertToDTO(HistoriqueAction historique) {
        return HistoriqueActionDTO.builder()
                .id(historique.getId())
                .action(historique.getAction())
                .entite(historique.getEntite())
                .entiteId(historique.getEntiteId())
                .anciennesValeurs(historique.getAnciennesValeurs())
                .nouvellesValeurs(historique.getNouvellesValeurs())
                .dateAction(historique.getDateAction())
                .utilisateurId(historique.getUtilisateur() != null ? historique.getUtilisateur().getId() : null)
                .utilisateurNom(historique.getUtilisateur() != null ?
                        historique.getUtilisateur().getNom() + " " + historique.getUtilisateur().getPrenom() : "Système")
                .utilisateurEmail(historique.getUtilisateur() != null ? historique.getUtilisateur().getEmail() : null)
                .build();
    }
}