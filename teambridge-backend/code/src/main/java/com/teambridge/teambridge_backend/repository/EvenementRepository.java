package com.teambridge.teambridge_backend.repository;

import com.teambridge.teambridge_backend.entity.Evenement;
import com.teambridge.teambridge_backend.entity.Projet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EvenementRepository extends JpaRepository<Evenement, Long> {
    List<Evenement> findByProjet(Projet projet);
    List<Evenement> findByDateDebutBetween(LocalDateTime debut, LocalDateTime fin);

    @Query("SELECT e FROM Evenement e WHERE e.dateDebut > CURRENT_TIMESTAMP ORDER BY e.dateDebut ASC")
    List<Evenement> findProchainsEvenements();

    @Query("SELECT e FROM Evenement e JOIN e.participants p WHERE p.id = :userId")
    List<Evenement> findEvenementsByParticipant(@Param("userId") Long userId);
}