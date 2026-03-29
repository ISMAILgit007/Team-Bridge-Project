package com.teambridge.teambridge_backend.dto.request;

import com.teambridge.teambridge_backend.entity.NiveauCompetence;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CompetenceRequiseRequest {

    @NotNull(message = "La compétence est obligatoire")
    private Long competenceId;

    @NotNull(message = "Le niveau minimum est obligatoire")
    private NiveauCompetence niveauMinimum;

    @Min(value = 1, message = "La priorité doit être au moins 1")
    private Integer priorite = 1;

    private boolean obligatoire = true;
}