package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class EquipeDTO {
    private Long id;
    private String nom;
    private String description;
    private String departement;
    private LocalDateTime dateCreation;

    private Long chefId;
    private String chefNom;
    private String chefPrenom;

    private Integer nbMembres;
    private Integer nbProjets;
    private List<UserDTO> membresRecents;
}