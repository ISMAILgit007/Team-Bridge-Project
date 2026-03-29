package com.teambridge.teambridge_backend.service;

import com.teambridge.teambridge_backend.dto.response.NotificationDTO;
import com.teambridge.teambridge_backend.entity.*;

import java.util.List;

public interface NotificationService {

    // Notifications de tâches
    void notifyTacheAssigned(User user, Tache tache);
    void notifyTacheTerminee(Tache tache);
    void notifyTacheStatutChange(Tache tache);

    // Notifications de projets
    void notifyNewProjet(Projet projet);
    void notifyProjetTermine(Projet projet);
    void notifyAddedToProjet(User user, Projet projet);

    // Notifications d'événements
    void notifyNewEvenement(Evenement evenement);
    void notifyInscriptionEvenement(User user, Evenement evenement);

    // Notifications de commentaires
    void notifyNewComment(Commentaire commentaire);

    // Rappels
    void sendRappelEcheances();

    // Gestion des notifications
    List<NotificationDTO> getUnreadNotifications(Long userId);
    List<NotificationDTO> getAllNotifications(Long userId);
    void markAsRead(Long notificationId);
    void markAllAsRead(Long userId);
}