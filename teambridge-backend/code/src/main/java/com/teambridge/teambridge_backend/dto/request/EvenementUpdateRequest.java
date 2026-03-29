package com.teambridge.teambridge_backend.dto.request;

import com.teambridge.teambridge_backend.entity.TypeEvenement;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EvenementUpdateRequest {

    @Size(min = 3, max = 100, message = "Le nom doit contenir entre 3 et 100 caractères")
    private String nom;

    private TypeEvenement type;

    @Future(message = "La date de début doit être dans le futur")
    private LocalDateTime dateDebut;

    @Future(message = "La date de fin doit être dans le futur")
    private LocalDateTime dateFin;

    @Size(max = 200, message = "Le lieu ne peut pas dépasser 200 caractères")
    private String lieu;

    @Size(max = 1000, message = "La description ne peut pas dépasser 1000 caractères")
    private String description;

    @Positive(message = "La capacité maximale doit être positive")
    private Integer capaciteMax;
}