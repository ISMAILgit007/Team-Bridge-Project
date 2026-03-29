package com.teambridge.teambridge_backend.dto.response;

import com.teambridge.teambridge_backend.entity.TypeEvenement;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class EvenementDTO {
    private Long id;
    private String nom;
    private TypeEvenement type;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String lieu;
    private String description;
    private Integer capaciteMax;

    private Long projetId;
    private String projetNom;

    private Integer nbParticipants;
    private List<UserDTO> participantsRecents;
    private Boolean estComplet;
    private Boolean estPasse;
}