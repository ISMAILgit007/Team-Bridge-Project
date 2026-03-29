package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CompetenceDTO {
    private Long id;
    private String nom;
    private String description;
    private String categorie;
    private Integer nbUtilisateurs;
}