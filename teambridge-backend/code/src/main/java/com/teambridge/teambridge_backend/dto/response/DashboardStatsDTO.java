package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardStatsDTO {
    // Utilisateurs
    private Integer nbUtilisateurs;
    private Integer nbAdmins;
    private Integer nbResponsables;
    private Integer nbMembres;

    // Projets
    private Integer nbProjets;
    private Integer nbProjetsEnCours;
    private Integer nbProjetsTermines;
    private Integer nbProjetsEnRetard;

    // Tâches
    private Integer nbTaches;
    private Integer nbTachesTerminees;
    private Integer nbTachesEnRetard;

    // Budget
    private Double budgetTotalPrevu;
    private Double budgetTotalConsomme;
    private Double pourcentageBudgetGlobal;

    // Événements
    private Integer nbEvenementsAVenir;

    // Graphiques
    private Map<String, Integer> projetsParStatut;
    private Map<String, Integer> tachesParPriorite;
    private List<ActiviteRecenteDTO> activitesRecentes;
}