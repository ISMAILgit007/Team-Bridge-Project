package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class HistoriqueActionDTO {
    private Long id;
    private String action;
    private String entite;
    private Long entiteId;
    private String anciennesValeurs;
    private String nouvellesValeurs;
    private LocalDateTime dateAction;
    private Long utilisateurId;
    private String utilisateurNom;
    private String utilisateurEmail;
}