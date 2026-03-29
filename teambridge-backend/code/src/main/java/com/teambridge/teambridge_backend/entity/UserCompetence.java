package com.teambridge.teambridge_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_competences")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCompetence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "competence_id", nullable = false)
    private Competence competence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NiveauCompetence niveau;

    @Column(name = "annees_experience")
    private Integer anneesExperience;

    @Column(name = "date_acquisition")
    private LocalDateTime dateAcquisition;

    @Column(columnDefinition = "TEXT")
    private String commentaire; // Ex: "Certifié AWS", "Formation XYZ"

    @PrePersist
    protected void onCreate() {
        dateAcquisition = LocalDateTime.now();
    }
}