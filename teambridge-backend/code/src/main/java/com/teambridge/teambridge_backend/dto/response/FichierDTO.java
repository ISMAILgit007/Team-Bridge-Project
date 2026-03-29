package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class FichierDTO {
    private Long id;
    private String nomOriginal;
    private String typeMime;
    private Long taille;
    private String tailleLisible;
    private LocalDateTime dateUpload;

    private Long uploadParId;
    private String uploadParNom;

    private Long projetId;
    private String projetNom;

    private Long tacheId;
    private String tacheTitre;
}