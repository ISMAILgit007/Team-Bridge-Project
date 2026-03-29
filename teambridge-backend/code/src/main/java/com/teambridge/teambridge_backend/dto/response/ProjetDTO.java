package com.teambridge.teambridge_backend.dto.response;

import com.teambridge.teambridge_backend.entity.StatutProjet;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class ProjetDTO {
    private Long id;
    private String nom;
    private String description;
    private LocalDate dateDebut;
    private LocalDate dateFinPrevue;
    private Double budgetPrevu;
    private Double budgetConsomme;
    private Double pourcentageBudget;
    private String responsableNom;
    private Long responsableId;
    private String equipeNom;
    private Long equipeId;
    private StatutProjet statut;
    private Integer nbTaches;
    private Integer nbTachesTerminees;
    private Integer nbParticipants;
    private List<UserDTO> participants;
    private Boolean estEnRetard;
}