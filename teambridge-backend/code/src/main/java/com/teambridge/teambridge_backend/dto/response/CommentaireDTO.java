package com.teambridge.teambridge_backend.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class CommentaireDTO {
    private Long id;
    private String contenu;
    private LocalDateTime dateCreation;

    private Long auteurId;
    private String auteurNom;
    private String auteurPrenom;
    private String auteurPhotoUrl;

    private Long parentId;
    private List<CommentaireDTO> reponses;
}