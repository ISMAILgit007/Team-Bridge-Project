package com.teambridge.teambridge_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false, length = 60)
    private String password;

    @Column(nullable = false, length = 50)
    private String nom;

    @Column(nullable = false, length = 50)
    private String prenom;

    @Column(length = 20)
    private String telephone;

    @Column(columnDefinition = "TEXT")
    private String adresse;

    @Column(length = 255)
    private String photoUrl;

    @Column(length = 100)
    private String poste; // Ex: "Développeur", "Chef de projet"

    @Column(columnDefinition = "TEXT")
    private String bio; // Description personnelle

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "date_inscription", nullable = false)
    private LocalDateTime dateInscription;

    @Column(name = "derniere_connexion")
    private LocalDateTime derniereConnexion;

    // Relations existantes
    @OneToMany(mappedBy = "responsable")
    private List<Projet> projetsResponsable;

    @OneToMany(mappedBy = "assigne")
    private List<Tache> tachesAssignees;

    @ManyToMany(mappedBy = "participants")
    private List<Evenement> evenements;

    // NOUVELLE RELATION : Compétences
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserCompetence> userCompetences;

    @PrePersist
    protected void onCreate() {
        dateInscription = LocalDateTime.now();
    }
}