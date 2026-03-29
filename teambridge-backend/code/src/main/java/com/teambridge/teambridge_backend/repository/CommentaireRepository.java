package com.teambridge.teambridge_backend.repository;

import com.teambridge.teambridge_backend.entity.Commentaire;
import com.teambridge.teambridge_backend.entity.Tache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommentaireRepository extends JpaRepository<Commentaire, Long> {

    List<Commentaire> findByTacheOrderByDateCreationAsc(Tache tache);

    List<Commentaire> findByParentIsNullOrderByDateCreationAsc(Tache tache);
}