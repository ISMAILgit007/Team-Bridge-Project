package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ActiviteRecenteDTO {
    private Long id;
    private String type; // "TACHE", "PROJET", "COMMENTAIRE"
    private String action;
    private String titre;
    private String description;
    private String lien;
    private String utilisateurNom;
    private LocalDateTime date;
}