package com.teambridge.teambridge_backend.service.impl;

import com.teambridge.teambridge_backend.dto.request.ProjetCreateRequest;
import com.teambridge.teambridge_backend.dto.request.ProjetUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.ProjetDTO;
import com.teambridge.teambridge_backend.dto.response.BudgetSuiviDTO;
import com.teambridge.teambridge_backend.dto.response.DashboardStatsDTO;
import com.teambridge.teambridge_backend.entity.*;
import com.teambridge.teambridge_backend.exception.*;
import com.teambridge.teambridge_backend.repository.*;
import com.teambridge.teambridge_backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjetServiceImpl implements ProjetService {

    private final ProjetRepository projetRepository;
    private final UserRepository userRepository;
    private final EquipeRepository equipeRepository;
    private final TacheRepository tacheRepository;
    private final NotificationService notificationService;
    private final HistoriqueService historiqueService;

    @Override
    @Transactional
    public ProjetDTO createProjet(ProjetCreateRequest request) {
        // Vérifier le responsable
        User responsable = userRepository.findById(request.getResponsableId())
                .orElseThrow(() -> new ResourceNotFoundException("Responsable", request.getResponsableId()));

        // Vérifier l'équipe si spécifiée
        Equipe equipe = null;
        if (request.getEquipeId() != null) {
            equipe = equipeRepository.findById(request.getEquipeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Équipe", request.getEquipeId()));
        }

        // Vérifier les dates
        if (request.getDateDebut() != null && request.getDateFinPrevue() != null
                && request.getDateDebut().isAfter(request.getDateFinPrevue())) {
            throw new BusinessRuleException(
                    "La date de début ne peut pas être après la date de fin",
                    "INVALID_DATES"
            );
        }

        // Créer le projet
        Projet projet = new Projet();
        projet.setNom(request.getNom());
        projet.setDescription(request.getDescription());
        projet.setDateDebut(request.getDateDebut());
        projet.setDateFinPrevue(request.getDateFinPrevue());
        projet.setBudgetPrevu(request.getBudgetPrevu());
        projet.setBudgetConsomme(0.0);
        projet.setResponsable(responsable);
        projet.setEquipe(equipe);
        projet.setStatut(request.getStatut() != null ? request.getStatut() : StatutProjet.IDEE);

        Projet savedProjet = projetRepository.save(projet);

        // Ajouter les participants initiaux
        if (request.getParticipantsIds() != null) {
            for (Long userId : request.getParticipantsIds()) {
                User participant = userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Participant", userId));
                savedProjet.getParticipants().add(participant);
            }
            projetRepository.save(savedProjet);
        }

        // Envoyer les notifications
        notificationService.notifyNewProjet(savedProjet);

        // Enregistrer l'historique
        historiqueService.logAction(
                responsable.getId(),
                TypeAction.CREATE,
                "Projet",
                savedProjet.getId(),
                null,
                "Création du projet: " + savedProjet.getNom()
        );

        return convertToDTO(savedProjet);
    }

    @Override
    @Transactional
    public ProjetDTO updateProjet(Long id, ProjetUpdateRequest request) {
        Projet projet = projetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", id));

        String oldState = captureProjetState(projet);

        if (request.getNom() != null) projet.setNom(request.getNom());
        if (request.getDescription() != null) projet.setDescription(request.getDescription());
        if (request.getDateDebut() != null) projet.setDateDebut(request.getDateDebut());
        if (request.getDateFinPrevue() != null) projet.setDateFinPrevue(request.getDateFinPrevue());
        if (request.getBudgetPrevu() != null) projet.setBudgetPrevu(request.getBudgetPrevu());

        if (request.getStatut() != null) {
            validateStatutTransition(projet.getStatut(), request.getStatut());
            projet.setStatut(request.getStatut());

            if (request.getStatut() == StatutProjet.TERMINE) {
                notificationService.notifyProjetTermine(projet);
            }
        }

        if (request.getResponsableId() != null) {
            User newResponsable = userRepository.findById(request.getResponsableId())
                    .orElseThrow(() -> new ResourceNotFoundException("Responsable", request.getResponsableId()));
            projet.setResponsable(newResponsable);
        }

        if (request.getEquipeId() != null) {
            Equipe newEquipe = equipeRepository.findById(request.getEquipeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Équipe", request.getEquipeId()));
            projet.setEquipe(newEquipe);
        }

        Projet updatedProjet = projetRepository.save(projet);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.UPDATE,
                "Projet",
                updatedProjet.getId(),
                oldState,
                captureProjetState(updatedProjet)
        );

        return convertToDTO(updatedProjet);
    }

    @Override
    @Transactional
    public void deleteProjet(Long id) {
        Projet projet = projetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", id));

        // Vérifier s'il y a des tâches en cours
        boolean hasActiveTasks = projet.getTaches().stream()
                .anyMatch(t -> t.getStatut() != StatutTache.TERMINEE);

        if (hasActiveTasks) {
            throw new BusinessRuleException(
                    "Impossible de supprimer un projet avec des tâches non terminées",
                    "PROJECT_HAS_ACTIVE_TASKS"
            );
        }

        projetRepository.delete(projet);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.DELETE,
                "Projet",
                id,
                captureProjetState(projet),
                null
        );
    }

    @Override
    public ProjetDTO findById(Long id) {
        return projetRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", id));
    }

    @Override
    public List<ProjetDTO> findAll() {
        return projetRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjetDTO> findByResponsable(Long responsableId) {
        User responsable = userRepository.findById(responsableId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", responsableId));

        return projetRepository.findByResponsable(responsable).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjetDTO> findByStatut(StatutProjet statut) {
        return projetRepository.findByStatut(statut).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjetDTO> findLateProjects() {
        return projetRepository.findLateProjects().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addParticipant(Long projetId, Long userId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", projetId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        if (projet.getParticipants().contains(user)) {
            throw new BusinessRuleException(
                    "L'utilisateur est déjà participant",
                    "USER_ALREADY_PARTICIPANT"
            );
        }

        projet.getParticipants().add(user);
        projetRepository.save(projet);

        notificationService.notifyAddedToProjet(user, projet);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.MEMBER_ADDED,
                "Projet",
                projetId,
                null,
                "Ajout du participant: " + user.getEmail()
        );
    }

    @Override
    @Transactional
    public void removeParticipant(Long projetId, Long userId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", projetId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        if (projet.getResponsable().getId().equals(userId)) {
            throw new BusinessRuleException(
                    "Impossible de retirer le responsable du projet",
                    "CANNOT_REMOVE_RESPONSABLE"
            );
        }

        boolean hasActiveTasks = projet.getTaches().stream()
                .filter(t -> t.getAssigne() != null)
                .anyMatch(t -> t.getAssigne().getId().equals(userId)
                        && t.getStatut() != StatutTache.TERMINEE);

        if (hasActiveTasks) {
            throw new BusinessRuleException(
                    "Impossible de retirer un participant avec des tâches non terminées",
                    "USER_HAS_ACTIVE_TASKS"
            );
        }

        projet.getParticipants().remove(user);
        projetRepository.save(projet);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.MEMBER_REMOVED,
                "Projet",
                projetId,
                null,
                "Retrait du participant: " + user.getEmail()
        );
    }

    @Override
    public BudgetSuiviDTO getBudgetSuivi(Long projetId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", projetId));

        Double budgetPrevu = projet.getBudgetPrevu() != null ? projet.getBudgetPrevu() : 0.0;
        Double budgetConsomme = projet.getBudgetConsomme() != null ? projet.getBudgetConsomme() : 0.0;
        Double budgetRestant = budgetPrevu - budgetConsomme;
        Double pourcentage = budgetPrevu > 0 ? (budgetConsomme / budgetPrevu) * 100 : 0;

        return BudgetSuiviDTO.builder()
                .projetId(projetId)
                .projetNom(projet.getNom())
                .budgetPrevu(budgetPrevu)
                .budgetConsomme(budgetConsomme)
                .budgetRestant(budgetRestant)
                .pourcentageConsomme(pourcentage)
                .alerte(budgetConsomme > budgetPrevu)
                .messageAlerte(budgetConsomme > budgetPrevu ?
                        "Budget dépassé de " + (budgetConsomme - budgetPrevu) + "€" : null)
                .build();
    }

    @Override
    public DashboardStatsDTO getDashboardStats() {
        List<Projet> tousProjets = projetRepository.findAll();
        List<Tache> toutesTaches = tacheRepository.findAll();

        // Projets par statut
        java.util.Map<String, Integer> projetsParStatut = tousProjets.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getStatut().name(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        // Tâches par priorité
        java.util.Map<String, Integer> tachesParPriorite = toutesTaches.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getPriorite().name(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        // Budget total
        Double budgetTotalPrevu = tousProjets.stream()
                .mapToDouble(p -> p.getBudgetPrevu() != null ? p.getBudgetPrevu() : 0)
                .sum();
        Double budgetTotalConsomme = tousProjets.stream()
                .mapToDouble(p -> p.getBudgetConsomme() != null ? p.getBudgetConsomme() : 0)
                .sum();

        return DashboardStatsDTO.builder()
                .nbProjets(tousProjets.size())
                .nbProjetsEnCours((int) tousProjets.stream().filter(p -> p.getStatut() == StatutProjet.EN_COURS).count())
                .nbProjetsTermines((int) tousProjets.stream().filter(p -> p.getStatut() == StatutProjet.TERMINE).count())
                .nbProjetsEnRetard(projetRepository.findLateProjects().size())
                .nbTaches(toutesTaches.size())
                .nbTachesTerminees((int) toutesTaches.stream().filter(t -> t.getStatut() == StatutTache.TERMINEE).count())
                .nbTachesEnRetard(tacheRepository.findLateTasks().size())
                .budgetTotalPrevu(budgetTotalPrevu)
                .budgetTotalConsomme(budgetTotalConsomme)
                .pourcentageBudgetGlobal(budgetTotalPrevu > 0 ? (budgetTotalConsomme / budgetTotalPrevu) * 100 : 0)
                .projetsParStatut(projetsParStatut)
                .tachesParPriorite(tachesParPriorite)
                .build();
    }

    private void validateStatutTransition(StatutProjet ancien, StatutProjet nouveau) {
        if (ancien == StatutProjet.TERMINE && nouveau != StatutProjet.TERMINE) {
            throw new BusinessRuleException(
                    "Un projet terminé ne peut pas être réouvert",
                    "INVALID_STATUS_TRANSITION"
            );
        }
        if (ancien == StatutProjet.SUSPENDU && nouveau == StatutProjet.IDEE) {
            throw new BusinessRuleException(
                    "Un projet suspendu ne peut pas repasser à l'état 'Idée'",
                    "INVALID_STATUS_TRANSITION"
            );
        }
    }

    private ProjetDTO convertToDTO(Projet projet) {
        int nbTaches = projet.getTaches() != null ? projet.getTaches().size() : 0;
        int nbTachesTerminees = projet.getTaches() != null ?
                (int) projet.getTaches().stream().filter(t -> t.getStatut() == StatutTache.TERMINEE).count() : 0;
        int nbParticipants = projet.getParticipants() != null ? projet.getParticipants().size() : 0;

        Double pourcentageBudget = projet.getBudgetPrevu() != null && projet.getBudgetPrevu() > 0 ?
                (projet.getBudgetConsomme() / projet.getBudgetPrevu()) * 100 : 0;

        boolean estEnRetard = projet.getDateFinPrevue() != null &&
                projet.getDateFinPrevue().isBefore(LocalDate.now()) &&
                projet.getStatut() != StatutProjet.TERMINE;

        return ProjetDTO.builder()
                .id(projet.getId())
                .nom(projet.getNom())
                .description(projet.getDescription())
                .dateDebut(projet.getDateDebut())
                .dateFinPrevue(projet.getDateFinPrevue())
                .budgetPrevu(projet.getBudgetPrevu())
                .budgetConsomme(projet.getBudgetConsomme())
                .pourcentageBudget(pourcentageBudget)
                .responsableNom(projet.getResponsable() != null ?
                        projet.getResponsable().getNom() + " " + projet.getResponsable().getPrenom() : null)
                .responsableId(projet.getResponsable() != null ? projet.getResponsable().getId() : null)
                .equipeNom(projet.getEquipe() != null ? projet.getEquipe().getNom() : null)
                .equipeId(projet.getEquipe() != null ? projet.getEquipe().getId() : null)
                .statut(projet.getStatut())
                .nbTaches(nbTaches)
                .nbTachesTerminees(nbTachesTerminees)
                .nbParticipants(nbParticipants)
                .estEnRetard(estEnRetard)
                .build();
    }

    private String captureProjetState(Projet projet) {
        return String.format("{\"nom\":\"%s\",\"statut\":\"%s\",\"budgetPrevu\":%f}",
                projet.getNom(), projet.getStatut(), projet.getBudgetPrevu());
    }

    private Long getCurrentUserId() {
        // À implémenter avec Spring Security
        return 1L;
    }
}