package com.teambridge.teambridge_backend.repository;

import com.teambridge.teambridge_backend.entity.CompetenceRequise;
import com.teambridge.teambridge_backend.entity.Tache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CompetenceRequiseRepository extends JpaRepository<CompetenceRequise, Long> {

    List<CompetenceRequise> findByTache(Tache tache);

    @Query("SELECT cr FROM CompetenceRequise cr WHERE cr.tache.id = :tacheId ORDER BY cr.priorite ASC")
    List<CompetenceRequise> findByTacheOrderByPriorite(@Param("tacheId") Long tacheId);
}