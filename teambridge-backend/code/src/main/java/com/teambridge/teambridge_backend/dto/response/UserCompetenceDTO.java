package com.teambridge.teambridge_backend.dto.response;

import com.teambridge.teambridge_backend.entity.NiveauCompetence;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserCompetenceDTO {
    private Long id;
    private Long competenceId;
    private String competenceNom;
    private String competenceCategorie;
    private NiveauCompetence niveau;
    private Integer anneesExperience;
    private String commentaire;
    private String niveauLibelle;
}