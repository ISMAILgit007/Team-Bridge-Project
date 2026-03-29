package com.teambridge.teambridge_backend.dto.response;

import com.teambridge.teambridge_backend.entity.Role;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class UserDTO {
    private Long id;
    private String email;
    private String nom;
    private String prenom;
    private String telephone;
    private String adresse;
    private String photoUrl;
    private Role role;
    private String poste;
    private String bio;
    private LocalDateTime dateInscription;
    private LocalDateTime derniereConnexion;

    // Statistiques optionnelles
    private Integer nbProjetsEnCours;
    private Integer nbTachesEnCours;
}