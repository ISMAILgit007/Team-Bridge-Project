package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class EvenementStatsDTO {
    private Integer nbTotalEvenements;
    private Integer nbProchainsEvenements;
    private Integer nbEvenementsPasse;
    private Integer totalParticipants;
    private Map<String, Long> nbParType;
    private Double moyenneParticipantsParEvenement;
}