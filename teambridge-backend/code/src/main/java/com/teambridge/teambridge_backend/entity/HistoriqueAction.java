package com.teambridge.teambridge_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "historique_actions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoriqueAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private User utilisateur;

    @Column(nullable = false, length = 50)
    private String action; // CREATE, UPDATE, DELETE, ASSIGN, etc.

    @Column(nullable = false, length = 50)
    private String entite; // Projet, Tache, User, Equipe

    @Column(name = "entite_id")
    private Long entiteId;

    @Column(columnDefinition = "TEXT")
    private String anciennesValeurs; // JSON des valeurs avant modification

    @Column(columnDefinition = "TEXT")
    private String nouvellesValeurs; // JSON des valeurs après modification

    @Column(length = 100)
    private String ipAdresse;

    @Column(name = "date_action", nullable = false)
    private LocalDateTime dateAction;

    @PrePersist
    protected void onCreate() {
        dateAction = LocalDateTime.now();
    }
}