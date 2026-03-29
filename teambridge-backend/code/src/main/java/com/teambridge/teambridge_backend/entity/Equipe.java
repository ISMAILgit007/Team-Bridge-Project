package com.teambridge.teambridge_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "equipes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Equipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 255)
    private String description;

    @Column(length = 50)
    private String departement; // Ex: "Technique", "Marketing", "Administratif"

    @ManyToOne
    @JoinColumn(name = "chef_id")
    private User chef; // Responsable de l'équipe

    @ManyToMany
    @JoinTable(
            name = "equipe_membres",
            joinColumns = @JoinColumn(name = "equipe_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> membres;

    @OneToMany(mappedBy = "equipe")
    private List<Projet> projets;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @PrePersist
    protected void onCreate() {
        dateCreation = LocalDateTime.now();
    }
}