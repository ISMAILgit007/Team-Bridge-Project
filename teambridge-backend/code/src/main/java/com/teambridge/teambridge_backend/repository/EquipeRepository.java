package com.teambridge.teambridge_backend.repository;

import com.teambridge.teambridge_backend.entity.Equipe;
import com.teambridge.teambridge_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface EquipeRepository extends JpaRepository<Equipe, Long> {

    List<Equipe> findByChef(User chef);

    @Query("SELECT e FROM Equipe e JOIN e.membres m WHERE m.id = :userId")
    List<Equipe> findEquipesByMembre(@Param("userId") Long userId);

    List<Equipe> findByDepartement(String departement);
}