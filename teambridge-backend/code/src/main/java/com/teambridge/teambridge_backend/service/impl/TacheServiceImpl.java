package com.teambridge.teambridge_backend.service.impl;

import com.teambridge.teambridge_backend.dto.request.TacheCreateRequest;
import com.teambridge.teambridge_backend.dto.request.TacheUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.TacheDTO;
import com.teambridge.teambridge_backend.dto.response.UserDTO;
import com.teambridge.teambridge_backend.dto.response.CommentaireDTO;
import com.teambridge.teambridge_backend.entity.*;
import com.teambridge.teambridge_backend.exception.*;
import com.teambridge.teambridge_backend.repository.*;
import com.teambridge.teambridge_backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TacheServiceImpl implements TacheService {

    private final TacheRepository tacheRepository;
    private final ProjetRepository projetRepository;
    private final UserRepository userRepository;
    private final CompetenceRepository competenceRepository;
    private final UserCompetenceRepository userCompetenceRepository;
    private final CommentaireRepository commentaireRepository;
    private final NotificationService notificationService;
    private final HistoriqueService historiqueService;

    @Override
    @Transactional
    public TacheDTO createTache(TacheCreateRequest request) {
        // Vérifier le projet
        Projet projet = projetRepository.findById(request.getProjetId())
                .orElseThrow(() -> new ResourceNotFoundException("Projet", request.getProjetId()));

        // Vérifier que le projet n'est pas terminé
        if (projet.getStatut() == StatutProjet.TERMINE) {
            throw new BusinessRuleException(
                    "Impossible d'ajouter une tâche à un projet terminé",
                    "PROJECT_CLOSED"
            );
        }

        // Vérifier l'assignation si spécifiée
        User assigne = null;
        if (request.getAssigneId() != null) {
            assigne = userRepository.findById(request.getAssigneId())
                    .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", request.getAssigneId()));

            // Vérifier que l'utilisateur fait partie du projet
            if (!projet.getParticipants().contains(assigne)
                    && !projet.getResponsable().getId().equals(assigne.getId())) {
                throw new BusinessRuleException(
                        "L'utilisateur assigné doit être membre du projet",
                        "USER_NOT_IN_PROJECT"
                );
            }
        }

        // Créer la tâche
        Tache tache = new Tache();
        tache.setTitre(request.getTitre());
        tache.setDescription(request.getDescription());
        tache.setDateEcheance(request.getDateEcheance());
        tache.setPriorite(request.getPriorite() != null ? request.getPriorite() : Priorite.MOYENNE);
        tache.setStatut(request.getStatut() != null ? request.getStatut() : StatutTache.A_FAIRE);
        tache.setProjet(projet);
        tache.setAssigne(assigne);

        Tache savedTache = tacheRepository.save(tache);

        // Envoyer les notifications
        if (assigne != null) {
            notificationService.notifyTacheAssigned(assigne, savedTache);
        }

        // Enregistrer l'historique
        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.CREATE,
                "Tache",
                savedTache.getId(),
                null,
                "Création de la tâche: " + savedTache.getTitre()
        );

        return convertToDTO(savedTache);
    }

    @Override
    @Transactional
    public TacheDTO updateTache(Long id, TacheUpdateRequest request) {
        Tache tache = tacheRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tâche", id));

        String oldState = captureTacheState(tache);

        if (request.getTitre() != null) tache.setTitre(request.getTitre());
        if (request.getDescription() != null) tache.setDescription(request.getDescription());
        if (request.getDateEcheance() != null) tache.setDateEcheance(request.getDateEcheance());
        if (request.getPriorite() != null) tache.setPriorite(request.getPriorite());

        if (request.getStatut() != null) {
            validateStatutTransition(tache.getStatut(), request.getStatut());
            tache.setStatut(request.getStatut());

            if (request.getStatut() == StatutTache.TERMINEE) {
                notificationService.notifyTacheTerminee(tache);
            }
        }

        if (request.getAssigneId() != null) {
            User newAssigne = userRepository.findById(request.getAssigneId())
                    .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", request.getAssigneId()));

            Projet projet = tache.getProjet();
            if (!projet.getParticipants().contains(newAssigne)
                    && !projet.getResponsable().getId().equals(newAssigne.getId())) {
                throw new BusinessRuleException(
                        "L'utilisateur assigné doit être membre du projet",
                        "USER_NOT_IN_PROJECT"
                );
            }

            tache.setAssigne(newAssigne);
            notificationService.notifyTacheAssigned(newAssigne, tache);
        }

        Tache updatedTache = tacheRepository.save(tache);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.UPDATE,
                "Tache",
                id,
                oldState,
                captureTacheState(updatedTache)
        );

        return convertToDTO(updatedTache);
    }

    @Override
    @Transactional
    public void deleteTache(Long id) {
        Tache tache = tacheRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tâche", id));

        tacheRepository.delete(tache);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.DELETE,
                "Tache",
                id,
                captureTacheState(tache),
                null
        );
    }

    @Override
    public TacheDTO findById(Long id) {
        return tacheRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Tâche", id));
    }

    @Override
    public List<TacheDTO> findAll() {
        return tacheRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TacheDTO> findByProjet(Long projetId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", projetId));

        return tacheRepository.findByProjet(projet).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TacheDTO> findByAssigne(Long assigneId) {
        User assigne = userRepository.findById(assigneId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", assigneId));

        return tacheRepository.findByAssigne(assigne).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TacheDTO> findLateTasks() {
        return tacheRepository.findLateTasks().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public TacheDTO changeStatut(Long id, StatutTache nouveauStatut) {
        Tache tache = tacheRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tâche", id));

        validateStatutTransition(tache.getStatut(), nouveauStatut);
        tache.setStatut(nouveauStatut);

        Tache updatedTache = tacheRepository.save(tache);

        notificationService.notifyTacheStatutChange(updatedTache);

        return convertToDTO(updatedTache);
    }

    @Override
    public List<UserDTO> suggestAssignees(Long tacheId) {
        Tache tache = tacheRepository.findById(tacheId)
                .orElseThrow(() -> new ResourceNotFoundException("Tâche", tacheId));

        Projet projet = tache.getProjet();
        List<User> participants = projet.getParticipants();
        participants.add(projet.getResponsable());

        return participants.stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
    }

    private void validateStatutTransition(StatutTache ancien, StatutTache nouveau) {
        if (ancien == StatutTache.TERMINEE && nouveau != StatutTache.TERMINEE) {
            throw new BusinessRuleException(
                    "Une tâche terminée ne peut pas être réouverte",
                    "INVALID_STATUS_TRANSITION"
            );
        }
        if (ancien == StatutTache.A_VALIDER && nouveau == StatutTache.A_FAIRE) {
            throw new BusinessRuleException(
                    "Une tâche en validation ne peut pas revenir à 'À faire'",
                    "INVALID_STATUS_TRANSITION"
            );
        }
    }

    private TacheDTO convertToDTO(Tache tache) {
        boolean estEnRetard = tache.getDateEcheance() != null &&
                tache.getDateEcheance().isBefore(LocalDate.now()) &&
                tache.getStatut() != StatutTache.TERMINEE;

        Integer joursRestants = null;
        if (tache.getDateEcheance() != null && !estEnRetard) {
            joursRestants = (int) ChronoUnit.DAYS.between(LocalDate.now(), tache.getDateEcheance());
        }

        // Récupérer les commentaires récents (5 derniers)
        List<CommentaireDTO> commentairesRecents = commentaireRepository.findByTacheOrderByDateCreationDesc(tache)
                .stream()
                .limit(5)
                .map(this::convertToCommentaireDTO)
                .collect(Collectors.toList());

        return TacheDTO.builder()
                .id(tache.getId())
                .titre(tache.getTitre())
                .description(tache.getDescription())
                .dateEcheance(tache.getDateEcheance())
                .priorite(tache.getPriorite())
                .statut(tache.getStatut())
                .projetId(tache.getProjet().getId())
                .projetNom(tache.getProjet().getNom())
                .assigneId(tache.getAssigne() != null ? tache.getAssigne().getId() : null)
                .assigneNom(tache.getAssigne() != null ? tache.getAssigne().getNom() : null)
                .assignePrenom(tache.getAssigne() != null ? tache.getAssigne().getPrenom() : null)
                .dateCreation(tache.getDateCreation())
                .estEnRetard(estEnRetard)
                .joursRestants(joursRestants)
                .commentairesRecents(commentairesRecents)
                .build();
    }

    private UserDTO convertToUserDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .role(user.getRole())
                .build();
    }

    private CommentaireDTO convertToCommentaireDTO(Commentaire commentaire) {
        return CommentaireDTO.builder()
                .id(commentaire.getId())
                .contenu(commentaire.getContenu())
                .dateCreation(commentaire.getDateCreation())
                .auteurId(commentaire.getAuteur().getId())
                .auteurNom(commentaire.getAuteur().getNom())
                .auteurPrenom(commentaire.getAuteur().getPrenom())
                .build();
    }

    private String captureTacheState(Tache tache) {
        return String.format("{\"titre\":\"%s\",\"statut\":\"%s\",\"priorite\":\"%s\"}",
                tache.getTitre(), tache.getStatut(), tache.getPriorite());
    }

    private Long getCurrentUserId() {
        return 1L;
    }
}