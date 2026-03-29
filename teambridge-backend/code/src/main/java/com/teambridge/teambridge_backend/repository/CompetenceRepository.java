package com.teambridge.teambridge_backend.repository;

import com.teambridge.teambridge_backend.entity.Competence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CompetenceRepository extends JpaRepository<Competence, Long> {

    Optional<Competence> findByNom(String nom);

    List<Competence> findByCategorie(String categorie);

    @Query("SELECT c FROM Competence c ORDER BY c.nom ASC")
    List<Competence> findAllOrderByNom();
}