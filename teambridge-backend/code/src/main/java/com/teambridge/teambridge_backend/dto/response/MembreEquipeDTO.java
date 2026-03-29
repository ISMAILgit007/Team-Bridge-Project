package com.teambridge.teambridge_backend.dto.response;

import com.teambridge.teambridge_backend.entity.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MembreEquipeDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private Role role;
    private String poste;
}