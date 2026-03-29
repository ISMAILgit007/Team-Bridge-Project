package com.teambridge.teambridge_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "competences_requises")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompetenceRequise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tache_id", nullable = false)
    private Tache tache;

    @ManyToOne
    @JoinColumn(name = "competence_id", nullable = false)
    private Competence competence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NiveauCompetence niveauMinimum;

    private Integer priorite; // 1 = indispensable, 2 = important, 3 = bonus
}