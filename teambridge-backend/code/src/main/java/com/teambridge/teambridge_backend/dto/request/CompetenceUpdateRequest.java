package com.teambridge.teambridge_backend.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CompetenceUpdateRequest {

    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    private String nom;

    @Size(max = 255, message = "La description ne peut pas dépasser 255 caractères")
    private String description;

    @Size(max = 50, message = "La catégorie ne peut pas dépasser 50 caractères")
    private String categorie;
}