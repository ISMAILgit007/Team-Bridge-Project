package com.teambridge.teambridge_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "taches")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tache {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "date_echeance")
    private LocalDate dateEcheance;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Priorite priorite;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatutTache statut;

    @ManyToOne
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;

    @ManyToOne
    @JoinColumn(name = "assigne_id")
    private User assigne;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    // NOUVELLE RELATION : Compétences requises
    @OneToMany(mappedBy = "tache", cascade = CascadeType.ALL)
    private List<CompetenceRequise> competencesRequises;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
}