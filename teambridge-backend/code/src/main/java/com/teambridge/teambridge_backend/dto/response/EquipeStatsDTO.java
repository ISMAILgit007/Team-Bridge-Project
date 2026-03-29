package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class EquipeStatsDTO {
    private Long equipeId;
    private String equipeNom;
    private Integer nbMembres;
    private Integer nbProjets;
    private Integer nbProjetsActifs;
    private Integer nbTachesTerminees;
    private List<String> competences;
    private Map<String, Integer> repartitionRoles;
}