package com.teambridge.teambridge_backend.dto.request;

import com.teambridge.teambridge_backend.entity.StatutProjet;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class ProjetCreateRequest {

    @NotBlank(message = "Le nom du projet est obligatoire")
    @Size(min = 3, max = 100, message = "Le nom doit contenir entre 3 et 100 caractères")
    private String nom;

    @Size(max = 1000, message = "La description ne peut pas dépasser 1000 caractères")
    private String description;

    @FutureOrPresent(message = "La date de début doit être aujourd'hui ou dans le futur")
    private LocalDate dateDebut;

    @Future(message = "La date de fin doit être dans le futur")
    private LocalDate dateFinPrevue;

    @Positive(message = "Le budget prévu doit être positif")
    private Double budgetPrevu;

    @NotNull(message = "Le responsable est obligatoire")
    private Long responsableId;

    private Long equipeId;

    private StatutProjet statut;

    private List<Long> participantsIds;
}