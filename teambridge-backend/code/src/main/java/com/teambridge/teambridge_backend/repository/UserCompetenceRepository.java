package com.teambridge.teambridge_backend.repository;

import com.teambridge.teambridge_backend.entity.UserCompetence;
import com.teambridge.teambridge_backend.entity.User;
import com.teambridge.teambridge_backend.entity.Competence;
import com.teambridge.teambridge_backend.entity.NiveauCompetence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserCompetenceRepository extends JpaRepository<UserCompetence, Long> {

    List<UserCompetence> findByUser(User user);

    List<UserCompetence> findByCompetence(Competence competence);

    @Query("SELECT uc FROM UserCompetence uc WHERE uc.user.id = :userId AND uc.niveau >= :niveau")
    List<UserCompetence> findByUserAndMinLevel(@Param("userId") Long userId, @Param("niveau") NiveauCompetence niveau);

    @Query("SELECT uc.user FROM UserCompetence uc WHERE uc.competence.id = :competenceId AND uc.niveau >= :niveauMin")
    List<User> findUsersWithCompetence(@Param("competenceId") Long competenceId, @Param("niveauMin") NiveauCompetence niveauMin);
}