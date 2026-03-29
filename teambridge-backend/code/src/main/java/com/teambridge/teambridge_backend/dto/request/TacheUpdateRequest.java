package com.teambridge.teambridge_backend.dto.request;

import com.teambridge.teambridge_backend.entity.Priorite;
import com.teambridge.teambridge_backend.entity.StatutTache;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TacheUpdateRequest {

    @Size(min = 3, max = 150, message = "Le titre doit contenir entre 3 et 150 caractères")
    private String titre;

    @Size(max = 1000, message = "La description ne peut pas dépasser 1000 caractères")
    private String description;

    @Future(message = "La date d'échéance doit être dans le futur")
    private LocalDate dateEcheance;

    private Priorite priorite;

    private StatutTache statut;

    private Long assigneId;
}