package com.teambridge.teambridge_backend.repository;

import com.teambridge.teambridge_backend.entity.Projet;
import com.teambridge.teambridge_backend.entity.StatutProjet;
import com.teambridge.teambridge_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjetRepository extends JpaRepository<Projet, Long> {
    List<Projet> findByResponsable(User responsable);
    List<Projet> findByStatut(StatutProjet statut);

    @Query("SELECT p FROM Projet p WHERE p.dateFinPrevue < CURRENT_DATE AND p.statut != 'TERMINE'")
    List<Projet> findLateProjects();

    @Query("SELECT p FROM Projet p JOIN p.participants u WHERE u.id = :userId")
    List<Projet> findProjectsByParticipant(@Param("userId") Long userId);
}