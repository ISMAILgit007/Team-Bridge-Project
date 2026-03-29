package com.teambridge.teambridge_backend.dto.response;

import com.teambridge.teambridge_backend.entity.Priorite;
import com.teambridge.teambridge_backend.entity.StatutTache;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TacheDTO {
    private Long id;
    private String titre;
    private String description;
    private LocalDate dateEcheance;
    private Priorite priorite;
    private StatutTache statut;

    private Long projetId;
    private String projetNom;

    private Long assigneId;
    private String assigneNom;
    private String assignePrenom;

    private LocalDateTime dateCreation;
    private Integer nbCommentaires;
    private Integer nbFichiers;

    private List<CommentaireDTO> commentairesRecents;
    private List<CompetenceRequiseDTO> competencesRequises;

    private Boolean estEnRetard;
    private Integer joursRestants;
}