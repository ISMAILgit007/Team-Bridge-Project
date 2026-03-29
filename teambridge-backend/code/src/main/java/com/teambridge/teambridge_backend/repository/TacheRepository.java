package com.teambridge.teambridge_backend.repository;

import com.teambridge.teambridge_backend.entity.Tache;
import com.teambridge.teambridge_backend.entity.Projet;
import com.teambridge.teambridge_backend.entity.User;
import com.teambridge.teambridge_backend.entity.StatutTache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TacheRepository extends JpaRepository<Tache, Long> {
    List<Tache> findByProjet(Projet projet);
    List<Tache> findByAssigne(User assigne);
    List<Tache> findByStatut(StatutTache statut);

    @Query("SELECT t FROM Tache t WHERE t.dateEcheance < CURRENT_DATE AND t.statut != 'TERMINEE'")
    List<Tache> findLateTasks();

    @Query("SELECT t FROM Tache t WHERE t.projet.id = :projetId AND t.statut = :statut")
    List<Tache> findByProjetAndStatut(@Param("projetId") Long projetId, @Param("statut") StatutTache statut);
}