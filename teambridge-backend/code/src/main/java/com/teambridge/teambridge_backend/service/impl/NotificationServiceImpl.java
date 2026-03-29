package com.teambridge.teambridge_backend.service.impl;

import com.teambridge.teambridge_backend.dto.response.NotificationDTO;
import com.teambridge.teambridge_backend.entity.*;
import com.teambridge.teambridge_backend.repository.*;
import com.teambridge.teambridge_backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final TacheRepository tacheRepository;
    private final EvenementRepository evenementRepository;

    @Override
    public void notifyTacheAssigned(User user, Tache tache) {
        Notification notification = createNotification(
                user,
                "Nouvelle tâche assignée",
                "Vous avez été assigné à la tâche: " + tache.getTitre() +
                        " (échéance: " + tache.getDateEcheance() + ")",
                TypeNotification.TACHE_ASSIGNEE,
                "/taches/" + tache.getId()
        );
        notificationRepository.save(notification);
    }

    @Override
    public void notifyTacheTerminee(Tache tache) {
        Projet projet = tache.getProjet();
        User responsable = projet.getResponsable();

        Notification notification = createNotification(
                responsable,
                "Tâche terminée",
                "La tâche '" + tache.getTitre() + "' du projet '" + projet.getNom() + "' a été terminée",
                TypeNotification.TACHE_TERMINEE,
                "/taches/" + tache.getId()
        );
        notificationRepository.save(notification);
    }

    @Override
    public void notifyTacheStatutChange(Tache tache) {
        if (tache.getAssigne() != null) {
            Notification notification = createNotification(
                    tache.getAssigne(),
                    "Changement de statut",
                    "La tâche '" + tache.getTitre() + "' a changé de statut: " + tache.getStatut(),
                    TypeNotification.TACHE_ECHEANCE,
                    "/taches/" + tache.getId()
            );
            notificationRepository.save(notification);
        }
    }

    @Override
    public void notifyNewProjet(Projet projet) {
        for (User participant : projet.getParticipants()) {
            Notification notification = createNotification(
                    participant,
                    "Nouveau projet",
                    "Vous avez été ajouté au projet: " + projet.getNom(),
                    TypeNotification.PROJET_NOUVEAU,
                    "/projets/" + projet.getId()
            );
            notificationRepository.save(notification);
        }
    }

    @Override
    public void notifyProjetTermine(Projet projet) {
        for (User participant : projet.getParticipants()) {
            Notification notification = createNotification(
                    participant,
                    "Projet terminé",
                    "Le projet '" + projet.getNom() + "' est maintenant terminé",
                    TypeNotification.PROJET_TERMINE,
                    "/projets/" + projet.getId()
            );
            notificationRepository.save(notification);
        }
    }

    @Override
    public void notifyAddedToProjet(User user, Projet projet) {
        Notification notification = createNotification(
                user,
                "Ajout à un projet",
                "Vous avez été ajouté au projet: " + projet.getNom(),
                TypeNotification.PROJET_NOUVEAU,
                "/projets/" + projet.getId()
        );
        notificationRepository.save(notification);
    }

    @Override
    public void notifyNewEvenement(Evenement evenement) {
        // Notifier tous les participants initiaux
        for (User participant : evenement.getParticipants()) {
            Notification notification = createNotification(
                    participant,
                    "Nouvel événement",
                    "Nouvel événement: " + evenement.getNom() +
                            " le " + evenement.getDateDebut().toLocalDate() +
                            " à " + evenement.getLieu(),
                    TypeNotification.RAPPEL,
                    "/evenements/" + evenement.getId()
            );
            notificationRepository.save(notification);
        }
    }

    @Override
    public void notifyInscriptionEvenement(User user, Evenement evenement) {
        Notification notification = createNotification(
                user,
                "Inscription confirmée",
                "Vous êtes inscrit à l'événement: " + evenement.getNom(),
                TypeNotification.RAPPEL,
                "/evenements/" + evenement.getId()
        );
        notificationRepository.save(notification);
    }

    @Override
    public void notifyNewComment(Commentaire commentaire) {
        Tache tache = commentaire.getTache();

        if (tache.getAssigne() != null && !tache.getAssigne().getId().equals(commentaire.getAuteur().getId())) {
            Notification notification = createNotification(
                    tache.getAssigne(),
                    "Nouveau commentaire",
                    "Nouveau commentaire sur la tâche '" + tache.getTitre() + "': " +
                            commentaire.getContenu().substring(0, Math.min(100, commentaire.getContenu().length())),
                    TypeNotification.COMMENTAIRE_NOUVEAU,
                    "/taches/" + tache.getId()
            );
            notificationRepository.save(notification);
        }
    }

    @Override
    @Scheduled(cron = "0 0 9 * * *") // Tous les jours à 9h
    public void sendRappelEcheances() {
        LocalDate today = LocalDate.now();
        LocalDate in3Days = today.plusDays(3);

        List<Tache> taches = tacheRepository.findTasksDueBetween(today, in3Days);

        for (Tache tache : taches) {
            if (tache.getAssigne() != null && tache.getStatut() != StatutTache.TERMINEE) {
                Notification notification = createNotification(
                        tache.getAssigne(),
                        "Rappel: échéance imminente",
                        "La tâche '" + tache.getTitre() + "' est due le " + tache.getDateEcheance(),
                        TypeNotification.RAPPEL,
                        "/taches/" + tache.getId()
                );
                notificationRepository.save(notification);
            }
        }
    }

    @Override
    public List<NotificationDTO> getUnreadNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        return notificationRepository.findByUserAndLuFalseOrderByDateCreationDesc(user).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<NotificationDTO> getAllNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        return notificationRepository.findByUserOrderByDateCreationDesc(user).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));
        notification.setLu(true);
        notificationRepository.save(notification);
    }

    @Override
    public void markAllAsRead(Long userId) {
        notificationRepository.marquerToutesCommeLues(userId);
    }

    private Notification createNotification(User user, String titre, String message,
                                            TypeNotification type, String lien) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitre(titre);
        notification.setMessage(message);
        notification.setType(type);
        notification.setLien(lien);
        notification.setLu(false);
        notification.setDateCreation(LocalDateTime.now());
        return notification;
    }

    private NotificationDTO convertToDTO(Notification notification) {
        return NotificationDTO.builder()
                .id(notification.getId())
                .titre(notification.getTitre())
                .message(notification.getMessage())
                .type(notification.getType())
                .lien(notification.getLien())
                .lu(notification.getLu())
                .dateCreation(notification.getDateCreation())
                .build();
    }
}