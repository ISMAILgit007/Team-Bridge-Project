package com.teambridge.teambridge_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "fichiers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Fichier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String nomOriginal;

    @Column(nullable = false, length = 255)
    private String nomStockage; // Nom généré unique

    @Column(nullable = false, length = 255)
    private String chemin;

    @Column(nullable = false, length = 50)
    private String typeMime;

    @Column(nullable = false)
    private Long taille; // En octets

    @ManyToOne
    @JoinColumn(name = "upload_par_id")
    private User uploadPar;

    @ManyToOne
    @JoinColumn(name = "projet_id")
    private Projet projet;

    @ManyToOne
    @JoinColumn(name = "tache_id")
    private Tache tache;

    @Column(name = "date_upload", nullable = false)
    private LocalDateTime dateUpload;

    @PrePersist
    protected void onCreate() {
        dateUpload = LocalDateTime.now();
    }
}