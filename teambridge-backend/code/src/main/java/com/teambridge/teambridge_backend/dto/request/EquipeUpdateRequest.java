package com.teambridge.teambridge_backend.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EquipeUpdateRequest {

    @Size(min = 3, max = 100, message = "Le nom doit contenir entre 3 et 100 caractères")
    private String nom;

    @Size(max = 255, message = "La description ne peut pas dépasser 255 caractères")
    private String description;

    @Size(max = 50, message = "Le département ne peut pas dépasser 50 caractères")
    private String departement;
}