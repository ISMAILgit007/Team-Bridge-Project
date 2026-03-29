package com.teambridge.teambridge_backend.dto.request;

import com.teambridge.teambridge_backend.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequest {

    @Size(max = 100, message = "L'email ne peut pas dépasser 100 caractères")
    @Email(message = "Format d'email invalide")
    private String email;

    @Size(min = 2, max = 50, message = "Le nom doit contenir entre 2 et 50 caractères")
    private String nom;

    @Size(min = 2, max = 50, message = "Le prénom doit contenir entre 2 et 50 caractères")
    private String prenom;

    @Pattern(regexp = "^(\\+\\d{1,3}[- ]?)?\\d{10}$", message = "Format de téléphone invalide")
    private String telephone;

    private String adresse;

    private Role role;

    private String poste;

    private String bio;

    private String photoUrl;
}