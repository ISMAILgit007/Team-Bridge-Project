package com.teambridge.teambridge_backend.service.impl;

import com.teambridge.teambridge_backend.dto.request.EvenementCreateRequest;
import com.teambridge.teambridge_backend.dto.request.EvenementUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.EvenementDTO;
import com.teambridge.teambridge_backend.dto.response.EvenementStatsDTO;
import com.teambridge.teambridge_backend.entity.*;
import com.teambridge.teambridge_backend.exception.*;
import com.teambridge.teambridge_backend.repository.*;
import com.teambridge.teambridge_backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EvenementServiceImpl implements EvenementService {

    private final EvenementRepository evenementRepository;
    private final ProjetRepository projetRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final HistoriqueService historiqueService;

    @Override
    @Transactional
    public EvenementDTO createEvenement(EvenementCreateRequest request) {
        // Vérifier le projet si spécifié
        Projet projet = null;
        if (request.getProjetId() != null) {
            projet = projetRepository.findById(request.getProjetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Projet", request.getProjetId()));
        }

        // Vérifier les dates
        if (request.getDateDebut().isAfter(request.getDateFin())) {
            throw new BusinessRuleException(
                    "La date de début ne peut pas être après la date de fin",
                    "INVALID_DATES"
            );
        }

        if (request.getDateDebut().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException(
                    "La date de début doit être dans le futur",
                    "PAST_DATE"
            );
        }

        // Créer l'événement
        Evenement evenement = new Evenement();
        evenement.setNom(request.getNom());
        evenement.setType(request.getType());
        evenement.setDateDebut(request.getDateDebut());
        evenement.setDateFin(request.getDateFin());
        evenement.setLieu(request.getLieu());
        evenement.setDescription(request.getDescription());
        evenement.setCapaciteMax(request.getCapaciteMax());
        evenement.setProjet(projet);

        Evenement savedEvenement = evenementRepository.save(evenement);

        // Ajouter les participants initiaux
        if (request.getParticipantsIds() != null) {
            for (Long userId : request.getParticipantsIds()) {
                User participant = userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Participant", userId));
                savedEvenement.getParticipants().add(participant);
            }
            evenementRepository.save(savedEvenement);
        }

        // Envoyer les notifications
        notificationService.notifyNewEvenement(savedEvenement);

        // Enregistrer l'historique
        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.CREATE,
                "Evenement",
                savedEvenement.getId(),
                null,
                "Création de l'événement: " + savedEvenement.getNom()
        );

        return convertToDTO(savedEvenement);
    }

    @Override
    @Transactional
    public EvenementDTO updateEvenement(Long id, EvenementUpdateRequest request) {
        Evenement evenement = evenementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Événement", id));

        if (request.getNom() != null) evenement.setNom(request.getNom());
        if (request.getType() != null) evenement.setType(request.getType());
        if (request.getLieu() != null) evenement.setLieu(request.getLieu());
        if (request.getDescription() != null) evenement.setDescription(request.getDescription());
        if (request.getCapaciteMax() != null) evenement.setCapaciteMax(request.getCapaciteMax());

        if (request.getDateDebut() != null && request.getDateFin() != null) {
            if (request.getDateDebut().isAfter(request.getDateFin())) {
                throw new BusinessRuleException("La date de début ne peut pas être après la date de fin", "INVALID_DATES");
            }
            evenement.setDateDebut(request.getDateDebut());
            evenement.setDateFin(request.getDateFin());
        } else if (request.getDateDebut() != null) {
            evenement.setDateDebut(request.getDateDebut());
        } else if (request.getDateFin() != null) {
            evenement.setDateFin(request.getDateFin());
        }

        Evenement updatedEvenement = evenementRepository.save(evenement);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.UPDATE,
                "Evenement",
                id,
                null,
                "Mise à jour de l'événement: " + updatedEvenement.getNom()
        );

        return convertToDTO(updatedEvenement);
    }

    @Override
    @Transactional
    public void deleteEvenement(Long id) {
        Evenement evenement = evenementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Événement", id));

        evenementRepository.delete(evenement);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.DELETE,
                "Evenement",
                id,
                null,
                "Suppression de l'événement: " + evenement.getNom()
        );
    }

    @Override
    public EvenementDTO findById(Long id) {
        return evenementRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Événement", id));
    }

    @Override
    public List<EvenementDTO> findAll() {
        return evenementRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EvenementDTO> findProchainsEvenements() {
        return evenementRepository.findProchainsEvenements().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EvenementDTO> findEvenementsByProjet(Long projetId) {
        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new ResourceNotFoundException("Projet", projetId));

        return evenementRepository.findByProjet(projet).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EvenementDTO> findEvenementsByParticipant(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        return evenementRepository.findEvenementsByParticipant(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EvenementDTO> findEvenementsEntreDates(LocalDateTime debut, LocalDateTime fin) {
        if (debut.isAfter(fin)) {
            throw new BusinessRuleException("La date de début ne peut pas être après la date de fin", "INVALID_DATES");
        }
        return evenementRepository.findByDateDebutBetween(debut, fin).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void inscrireParticipant(Long evenementId, Long userId) {
        Evenement evenement = evenementRepository.findById(evenementId)
                .orElseThrow(() -> new ResourceNotFoundException("Événement", evenementId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        // Vérifier si l'événement est passé
        if (evenement.getDateDebut().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException(
                    "Impossible de s'inscrire à un événement passé",
                    "PAST_EVENT"
            );
        }

        // Vérifier la capacité
        if (evenement.getCapaciteMax() != null
                && evenement.getParticipants().size() >= evenement.getCapaciteMax()) {
            throw new BusinessRuleException(
                    "L'événement est complet",
                    "EVENT_FULL"
            );
        }

        if (evenement.getParticipants().contains(user)) {
            throw new BusinessRuleException(
                    "L'utilisateur est déjà inscrit",
                    "ALREADY_REGISTERED"
            );
        }

        evenement.getParticipants().add(user);
        evenementRepository.save(evenement);

        notificationService.notifyInscriptionEvenement(user, evenement);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.MEMBER_ADDED,
                "Evenement",
                evenementId,
                null,
                "Inscription de: " + user.getEmail()
        );
    }

    @Override
    @Transactional
    public void desinscrireParticipant(Long evenementId, Long userId) {
        Evenement evenement = evenementRepository.findById(evenementId)
                .orElseThrow(() -> new ResourceNotFoundException("Événement", evenementId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        if (!evenement.getParticipants().contains(user)) {
            throw new BusinessRuleException(
                    "L'utilisateur n'est pas inscrit",
                    "NOT_REGISTERED"
            );
        }

        evenement.getParticipants().remove(user);
        evenementRepository.save(evenement);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.MEMBER_REMOVED,
                "Evenement",
                evenementId,
                null,
                "Désinscription de: " + user.getEmail()
        );
    }

    @Override
    public EvenementStatsDTO getEvenementStats() {
        List<Evenement> tousEvenements = evenementRepository.findAll();
        LocalDateTime now = LocalDateTime.now();

        long nbProchains = tousEvenements.stream()
                .filter(e -> e.getDateDebut().isAfter(now))
                .count();

        long nbPasse = tousEvenements.stream()
                .filter(e -> e.getDateFin().isBefore(now))
                .count();

        int totalParticipants = tousEvenements.stream()
                .mapToInt(e -> e.getParticipants().size())
                .sum();

        Map<String, Long> nbParType = tousEvenements.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getType().name(),
                        Collectors.counting()
                ));

        double moyenneParticipants = tousEvenements.isEmpty() ? 0 :
                (double) totalParticipants / tousEvenements.size();

        return EvenementStatsDTO.builder()
                .nbTotalEvenements(tousEvenements.size())
                .nbProchainsEvenements((int) nbProchains)
                .nbEvenementsPasse((int) nbPasse)
                .totalParticipants(totalParticipants)
                .nbParType(nbParType)
                .moyenneParticipantsParEvenement(moyenneParticipants)
                .build();
    }

    // Méthodes de conversion
    private EvenementDTO convertToDTO(Evenement evenement) {
        boolean estComplet = evenement.getCapaciteMax() != null &&
                evenement.getParticipants().size() >= evenement.getCapaciteMax();
        boolean estPasse = evenement.getDateFin().isBefore(LocalDateTime.now());

        return EvenementDTO.builder()
                .id(evenement.getId())
                .nom(evenement.getNom())
                .type(evenement.getType())
                .dateDebut(evenement.getDateDebut())
                .dateFin(evenement.getDateFin())
                .lieu(evenement.getLieu())
                .description(evenement.getDescription())
                .capaciteMax(evenement.getCapaciteMax())
                .projetId(evenement.getProjet() != null ? evenement.getProjet().getId() : null)
                .projetNom(evenement.getProjet() != null ? evenement.getProjet().getNom() : null)
                .nbParticipants(evenement.getParticipants().size())
                .estComplet(estComplet)
                .estPasse(estPasse)
                .build();
    }

    private Long getCurrentUserId() {
        return 1L;
    }
}