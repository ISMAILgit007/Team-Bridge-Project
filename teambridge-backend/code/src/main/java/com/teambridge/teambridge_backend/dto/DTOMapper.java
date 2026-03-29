package com.teambridge.teambridge_backend.mapper;

import com.teambridge.teambridge_backend.dto.request.*;
import com.teambridge.teambridge_backend.dto.response.*;
import com.teambridge.teambridge_backend.entity.*;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DTOMapper {

    // ============================================
    // CONVERSIONS VERS DTO (Entité -> DTO)
    // ============================================

    /**
     * Convertit un User en UserDTO
     */
    public UserDTO toUserDTO(User user) {
        if (user == null) return null;

        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .telephone(user.getTelephone())
                .adresse(user.getAdresse())
                .photoUrl(user.getPhotoUrl())
                .role(user.getRole())
                .poste(user.getPoste())
                .bio(user.getBio())
                .dateInscription(user.getDateInscription())
                .derniereConnexion(user.getDerniereConnexion())
                .nbProjetsEnCours(user.getProjetsResponsable() != null ?
                        (int) user.getProjetsResponsable().stream()
                                .filter(p -> p.getStatut() == StatutProjet.EN_COURS)
                                .count() : 0)
                .nbTachesEnCours(user.getTachesAssignees() != null ?
                        (int) user.getTachesAssignees().stream()
                                .filter(t -> t.getStatut() != StatutTache.TERMINEE)
                                .count() : 0)
                .build();
    }

    /**
     * Convertit une liste de User en liste de UserDTO
     */
    public List<UserDTO> toUserDTOList(List<User> users) {
        if (users == null) return null;
        return users.stream()
                .map(this::toUserDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit un Projet en ProjetDTO
     */
    public ProjetDTO toProjetDTO(Projet projet) {
        if (projet == null) return null;

        // Calcul du pourcentage du budget
        Double pourcentageBudget = null;
        if (projet.getBudgetPrevu() != null && projet.getBudgetPrevu() > 0) {
            pourcentageBudget = (projet.getBudgetConsomme() != null ? projet.getBudgetConsomme() : 0)
                    / projet.getBudgetPrevu() * 100;
        }

        // Vérifier si le projet est en retard
        boolean estEnRetard = projet.getDateFinPrevue() != null
                && projet.getDateFinPrevue().isBefore(java.time.LocalDate.now())
                && projet.getStatut() != StatutProjet.TERMINE;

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
                .nbTaches(projet.getTaches() != null ? projet.getTaches().size() : 0)
                .nbTachesTerminees(projet.getTaches() != null ?
                        (int) projet.getTaches().stream()
                                .filter(t -> t.getStatut() == StatutTache.TERMINEE)
                                .count() : 0)
                .nbParticipants(projet.getParticipants() != null ? projet.getParticipants().size() : 0)
                .participants(projet.getParticipants() != null ? toUserDTOList(projet.getParticipants()) : null)
                .estEnRetard(estEnRetard)
                .build();
    }

    /**
     * Convertit une liste de Projet en liste de ProjetDTO
     */
    public List<ProjetDTO> toProjetDTOList(List<Projet> projets) {
        if (projets == null) return null;
        return projets.stream()
                .map(this::toProjetDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une Tache en TacheDTO
     */
    public TacheDTO toTacheDTO(Tache tache) {
        if (tache == null) return null;

        // Vérifier si la tâche est en retard
        boolean estEnRetard = tache.getDateEcheance() != null
                && tache.getDateEcheance().isBefore(java.time.LocalDate.now())
                && tache.getStatut() != StatutTache.TERMINEE;

        // Calculer les jours restants
        Integer joursRestants = null;
        if (tache.getDateEcheance() != null && tache.getStatut() != StatutTache.TERMINEE) {
            joursRestants = (int) ChronoUnit.DAYS.between(
                    java.time.LocalDate.now(),
                    tache.getDateEcheance()
            );
        }

        return TacheDTO.builder()
                .id(tache.getId())
                .titre(tache.getTitre())
                .description(tache.getDescription())
                .dateEcheance(tache.getDateEcheance())
                .priorite(tache.getPriorite())
                .statut(tache.getStatut())
                .projetId(tache.getProjet() != null ? tache.getProjet().getId() : null)
                .projetNom(tache.getProjet() != null ? tache.getProjet().getNom() : null)
                .assigneId(tache.getAssigne() != null ? tache.getAssigne().getId() : null)
                .assigneNom(tache.getAssigne() != null ? tache.getAssigne().getNom() : null)
                .assignePrenom(tache.getAssigne() != null ? tache.getAssigne().getPrenom() : null)
                .dateCreation(tache.getDateCreation())
                .nbCommentaires(tache.getCommentaires() != null ? tache.getCommentaires().size() : 0)
                .nbFichiers(tache.getFichiers() != null ? tache.getFichiers().size() : 0)
                .commentairesRecents(tache.getCommentaires() != null ?
                        toCommentaireDTOList(tache.getCommentaires().stream()
                                .limit(5)
                                .collect(Collectors.toList())) : null)
                .competencesRequises(tache.getCompetencesRequises() != null ?
                        toCompetenceRequiseDTOList(tache.getCompetencesRequises()) : null)
                .estEnRetard(estEnRetard)
                .joursRestants(joursRestants)
                .build();
    }

    /**
     * Convertit une liste de Tache en liste de TacheDTO
     */
    public List<TacheDTO> toTacheDTOList(List<Tache> taches) {
        if (taches == null) return null;
        return taches.stream()
                .map(this::toTacheDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une Equipe en EquipeDTO
     */
    public EquipeDTO toEquipeDTO(Equipe equipe) {
        if (equipe == null) return null;

        return EquipeDTO.builder()
                .id(equipe.getId())
                .nom(equipe.getNom())
                .description(equipe.getDescription())
                .departement(equipe.getDepartement())
                .dateCreation(equipe.getDateCreation())
                .chefId(equipe.getChef() != null ? equipe.getChef().getId() : null)
                .chefNom(equipe.getChef() != null ? equipe.getChef().getNom() : null)
                .chefPrenom(equipe.getChef() != null ? equipe.getChef().getPrenom() : null)
                .nbMembres(equipe.getMembres() != null ? equipe.getMembres().size() : 0)
                .nbProjets(equipe.getProjets() != null ? equipe.getProjets().size() : 0)
                .membresRecents(equipe.getMembres() != null ?
                        toUserDTOList(equipe.getMembres().stream()
                                .limit(10)
                                .collect(Collectors.toList())) : null)
                .build();
    }

    /**
     * Convertit une liste de Equipe en liste de EquipeDTO
     */
    public List<EquipeDTO> toEquipeDTOList(List<Equipe> equipes) {
        if (equipes == null) return null;
        return equipes.stream()
                .map(this::toEquipeDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une Competence en CompetenceDTO
     */
    public CompetenceDTO toCompetenceDTO(Competence competence) {
        if (competence == null) return null;

        return CompetenceDTO.builder()
                .id(competence.getId())
                .nom(competence.getNom())
                .description(competence.getDescription())
                .categorie(competence.getCategorie())
                .build();
    }

    /**
     * Convertit une liste de Competence en liste de CompetenceDTO
     */
    public List<CompetenceDTO> toCompetenceDTOList(List<Competence> competences) {
        if (competences == null) return null;
        return competences.stream()
                .map(this::toCompetenceDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit un UserCompetence en UserCompetenceDTO
     */
    public UserCompetenceDTO toUserCompetenceDTO(UserCompetence userCompetence) {
        if (userCompetence == null) return null;

        String niveauLibelle = "";
        if (userCompetence.getNiveau() != null) {
            switch (userCompetence.getNiveau()) {
                case DEBUTANT: niveauLibelle = "Débutant"; break;
                case INTERMEDIAIRE: niveauLibelle = "Intermédiaire"; break;
                case CONFIRME: niveauLibelle = "Confirmé"; break;
                case EXPERT: niveauLibelle = "Expert"; break;
            }
        }

        return UserCompetenceDTO.builder()
                .id(userCompetence.getId())
                .competenceId(userCompetence.getCompetence() != null ?
                        userCompetence.getCompetence().getId() : null)
                .competenceNom(userCompetence.getCompetence() != null ?
                        userCompetence.getCompetence().getNom() : null)
                .competenceCategorie(userCompetence.getCompetence() != null ?
                        userCompetence.getCompetence().getCategorie() : null)
                .niveau(userCompetence.getNiveau())
                .anneesExperience(userCompetence.getAnneesExperience())
                .commentaire(userCompetence.getCommentaire())
                .niveauLibelle(niveauLibelle)
                .build();
    }

    /**
     * Convertit un Evenement en EvenementDTO
     */
    public EvenementDTO toEvenementDTO(Evenement evenement) {
        if (evenement == null) return null;

        boolean estComplet = evenement.getCapaciteMax() != null
                && evenement.getParticipants() != null
                && evenement.getParticipants().size() >= evenement.getCapaciteMax();

        boolean estPasse = evenement.getDateFin() != null
                && evenement.getDateFin().isBefore(LocalDateTime.now());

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
                .nbParticipants(evenement.getParticipants() != null ? evenement.getParticipants().size() : 0)
                .participantsRecents(evenement.getParticipants() != null ?
                        toUserDTOList(evenement.getParticipants().stream()
                                .limit(10)
                                .collect(Collectors.toList())) : null)
                .estComplet(estComplet)
                .estPasse(estPasse)
                .build();
    }

    /**
     * Convertit un Commentaire en CommentaireDTO
     */
    public CommentaireDTO toCommentaireDTO(Commentaire commentaire) {
        if (commentaire == null) return null;

        return CommentaireDTO.builder()
                .id(commentaire.getId())
                .contenu(commentaire.getContenu())
                .dateCreation(commentaire.getDateCreation())
                .auteurId(commentaire.getAuteur() != null ? commentaire.getAuteur().getId() : null)
                .auteurNom(commentaire.getAuteur() != null ? commentaire.getAuteur().getNom() : null)
                .auteurPrenom(commentaire.getAuteur() != null ? commentaire.getAuteur().getPrenom() : null)
                .auteurPhotoUrl(commentaire.getAuteur() != null ? commentaire.getAuteur().getPhotoUrl() : null)
                .parentId(commentaire.getParent() != null ? commentaire.getParent().getId() : null)
                .reponses(commentaire.getReponses() != null ?
                        toCommentaireDTOList(commentaire.getReponses()) : null)
                .build();
    }

    /**
     * Convertit une liste de Commentaire en liste de CommentaireDTO
     */
    public List<CommentaireDTO> toCommentaireDTOList(List<Commentaire> commentaires) {
        if (commentaires == null) return null;
        return commentaires.stream()
                .map(this::toCommentaireDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit un CompetenceRequise en CompetenceRequiseDTO
     */
    public CompetenceRequiseDTO toCompetenceRequiseDTO(CompetenceRequise competenceRequise) {
        if (competenceRequise == null) return null;

        return CompetenceRequiseDTO.builder()
                .id(competenceRequise.getId())
                .competenceId(competenceRequise.getCompetence() != null ?
                        competenceRequise.getCompetence().getId() : null)
                .competenceNom(competenceRequise.getCompetence() != null ?
                        competenceRequise.getCompetence().getNom() : null)
                .competenceCategorie(competenceRequise.getCompetence() != null ?
                        competenceRequise.getCompetence().getCategorie() : null)
                .niveauMinimum(competenceRequise.getNiveauMinimum())
                .priorite(competenceRequise.getPriorite())
                .build();
    }

    /**
     * Convertit une liste de CompetenceRequise en liste de CompetenceRequiseDTO
     */
    public List<CompetenceRequiseDTO> toCompetenceRequiseDTOList(List<CompetenceRequise> competencesRequises) {
        if (competencesRequises == null) return null;
        return competencesRequises.stream()
                .map(this::toCompetenceRequiseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit une Notification en NotificationDTO
     */
    public NotificationDTO toNotificationDTO(Notification notification) {
        if (notification == null) return null;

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

    /**
     * Convertit une liste de Notification en liste de NotificationDTO
     */
    public List<NotificationDTO> toNotificationDTOList(List<Notification> notifications) {
        if (notifications == null) return null;
        return notifications.stream()
                .map(this::toNotificationDTO)
                .collect(Collectors.toList());
    }

    /**
     * Convertit un Fichier en FichierDTO
     */
    public FichierDTO toFichierDTO(Fichier fichier) {
        if (fichier == null) return null;

        // Taille lisible
        String tailleLisible = formatFileSize(fichier.getTaille());

        return FichierDTO.builder()
                .id(fichier.getId())
                .nomOriginal(fichier.getNomOriginal())
                .typeMime(fichier.getTypeMime())
                .taille(fichier.getTaille())
                .tailleLisible(tailleLisible)
                .dateUpload(fichier.getDateUpload())
                .uploadParId(fichier.getUploadPar() != null ? fichier.getUploadPar().getId() : null)
                .uploadParNom(fichier.getUploadPar() != null ?
                        fichier.getUploadPar().getNom() + " " + fichier.getUploadPar().getPrenom() : null)
                .projetId(fichier.getProjet() != null ? fichier.getProjet().getId() : null)
                .projetNom(fichier.getProjet() != null ? fichier.getProjet().getNom() : null)
                .tacheId(fichier.getTache() != null ? fichier.getTache().getId() : null)
                .tacheTitre(fichier.getTache() != null ? fichier.getTache().getTitre() : null)
                .build();
    }

    // ============================================
    // CONVERSIONS VERS ENTITÉ (DTO -> Entité)
    // ============================================

    /**
     * Convertit un UserCreateRequest en User (entité)
     */
    public User toUserEntity(UserCreateRequest request) {
        if (request == null) return null;

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword()); // Attention: sera hashé plus tard
        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setTelephone(request.getTelephone());
        user.setAdresse(request.getAdresse());
        user.setRole(request.getRole() != null ? request.getRole() : Role.MEMBRE);
        user.setPoste(request.getPoste());
        user.setBio(request.getBio());
        user.setDateInscription(LocalDateTime.now());

        return user;
    }

    /**
     * Convertit un ProjetCreateRequest en Projet (entité)
     */
    public Projet toProjetEntity(ProjetCreateRequest request) {
        if (request == null) return null;

        Projet projet = new Projet();
        projet.setNom(request.getNom());
        projet.setDescription(request.getDescription());
        projet.setDateDebut(request.getDateDebut());
        projet.setDateFinPrevue(request.getDateFinPrevue());
        projet.setBudgetPrevu(request.getBudgetPrevu());
        projet.setBudgetConsomme(0.0);
        projet.setStatut(request.getStatut() != null ? request.getStatut() : StatutProjet.IDEE);

        return projet;
    }

    /**
     * Convertit un TacheCreateRequest en Tache (entité)
     */
    public Tache toTacheEntity(TacheCreateRequest request) {
        if (request == null) return null;

        Tache tache = new Tache();
        tache.setTitre(request.getTitre());
        tache.setDescription(request.getDescription());
        tache.setDateEcheance(request.getDateEcheance());
        tache.setPriorite(request.getPriorite() != null ? request.getPriorite() : Priorite.MOYENNE);
        tache.setStatut(request.getStatut() != null ? request.getStatut() : StatutTache.A_FAIRE);

        return tache;
    }

    /**
     * Convertit un EquipeCreateRequest en Equipe (entité)
     */
    public Equipe toEquipeEntity(EquipeCreateRequest request) {
        if (request == null) return null;

        Equipe equipe = new Equipe();
        equipe.setNom(request.getNom());
        equipe.setDescription(request.getDescription());
        equipe.setDepartement(request.getDepartement());
        equipe.setDateCreation(LocalDateTime.now());

        return equipe;
    }

    /**
     * Convertit un CompetenceCreateRequest en Competence (entité)
     */
    public Competence toCompetenceEntity(CompetenceCreateRequest request) {
        if (request == null) return null;

        Competence competence = new Competence();
        competence.setNom(request.getNom());
        competence.setDescription(request.getDescription());
        competence.setCategorie(request.getCategorie());

        return competence;
    }

    /**
     * Convertit un EvenementCreateRequest en Evenement (entité)
     */
    public Evenement toEvenementEntity(EvenementCreateRequest request) {
        if (request == null) return null;

        Evenement evenement = new Evenement();
        evenement.setNom(request.getNom());
        evenement.setType(request.getType());
        evenement.setDateDebut(request.getDateDebut());
        evenement.setDateFin(request.getDateFin());
        evenement.setLieu(request.getLieu());
        evenement.setDescription(request.getDescription());
        evenement.setCapaciteMax(request.getCapaciteMax());

        return evenement;
    }

    /**
     * Convertit un CommentaireCreateRequest en Commentaire (entité)
     */
    public Commentaire toCommentaireEntity(CommentaireCreateRequest request) {
        if (request == null) return null;

        Commentaire commentaire = new Commentaire();
        commentaire.setContenu(request.getContenu());
        commentaire.setDateCreation(LocalDateTime.now());

        return commentaire;
    }

    // ============================================
    // MÉTHODES UTILITAIRES
    // ============================================

    /**
     * Met à jour un User existant avec les données d'un UserUpdateRequest
     */
    public void updateUserFromRequest(User user, UserUpdateRequest request) {
        if (user == null || request == null) return;

        if (request.getEmail() != null) user.setEmail(request.getEmail());
        if (request.getNom() != null) user.setNom(request.getNom());
        if (request.getPrenom() != null) user.setPrenom(request.getPrenom());
        if (request.getTelephone() != null) user.setTelephone(request.getTelephone());
        if (request.getAdresse() != null) user.setAdresse(request.getAdresse());
        if (request.getRole() != null) user.setRole(request.getRole());
        if (request.getPoste() != null) user.setPoste(request.getPoste());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getPhotoUrl() != null) user.setPhotoUrl(request.getPhotoUrl());
    }

    /**
     * Met à jour un Projet existant avec les données d'un ProjetUpdateRequest
     */
    public void updateProjetFromRequest(Projet projet, ProjetUpdateRequest request) {
        if (projet == null || request == null) return;

        if (request.getNom() != null) projet.setNom(request.getNom());
        if (request.getDescription() != null) projet.setDescription(request.getDescription());
        if (request.getDateDebut() != null) projet.setDateDebut(request.getDateDebut());
        if (request.getDateFinPrevue() != null) projet.setDateFinPrevue(request.getDateFinPrevue());
        if (request.getBudgetPrevu() != null) projet.setBudgetPrevu(request.getBudgetPrevu());
        if (request.getStatut() != null) projet.setStatut(request.getStatut());
    }

    /**
     * Met à jour une Tache existante avec les données d'un TacheUpdateRequest
     */
    public void updateTacheFromRequest(Tache tache, TacheUpdateRequest request) {
        if (tache == null || request == null) return;

        if (request.getTitre() != null) tache.setTitre(request.getTitre());
        if (request.getDescription() != null) tache.setDescription(request.getDescription());
        if (request.getDateEcheance() != null) tache.setDateEcheance(request.getDateEcheance());
        if (request.getPriorite() != null) tache.setPriorite(request.getPriorite());
        if (request.getStatut() != null) tache.setStatut(request.getStatut());
    }

    /**
     * Met à jour une Equipe existante avec les données d'un EquipeUpdateRequest
     */
    public void updateEquipeFromRequest(Equipe equipe, EquipeUpdateRequest request) {
        if (equipe == null || request == null) return;

        if (request.getNom() != null) equipe.setNom(request.getNom());
        if (request.getDescription() != null) equipe.setDescription(request.getDescription());
        if (request.getDepartement() != null) equipe.setDepartement(request.getDepartement());
    }

    /**
     * Met à jour une Competence existante avec les données d'un CompetenceUpdateRequest
     */
    public void updateCompetenceFromRequest(Competence competence, CompetenceUpdateRequest request) {
        if (competence == null || request == null) return;

        if (request.getNom() != null) competence.setNom(request.getNom());
        if (request.getDescription() != null) competence.setDescription(request.getDescription());
        if (request.getCategorie() != null) competence.setCategorie(request.getCategorie());
    }

    /**
     * Met à jour un Evenement existant avec les données d'un EvenementUpdateRequest
     */
    public void updateEvenementFromRequest(Evenement evenement, EvenementUpdateRequest request) {
        if (evenement == null || request == null) return;

        if (request.getNom() != null) evenement.setNom(request.getNom());
        if (request.getType() != null) evenement.setType(request.getType());
        if (request.getDateDebut() != null) evenement.setDateDebut(request.getDateDebut());
        if (request.getDateFin() != null) evenement.setDateFin(request.getDateFin());
        if (request.getLieu() != null) evenement.setLieu(request.getLieu());
        if (request.getDescription() != null) evenement.setDescription(request.getDescription());
        if (request.getCapaciteMax() != null) evenement.setCapaciteMax(request.getCapaciteMax());
    }

    // ============================================
    // MÉTHODES PRIVÉES
    // ============================================

    /**
     * Formate la taille d'un fichier en format lisible
     */
    private String formatFileSize(Long size) {
        if (size == null) return "0 B";

        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIndex = 0;
        double fileSize = size;

        while (fileSize >= 1024 && unitIndex < units.length - 1) {
            fileSize /= 1024;
            unitIndex++;
        }

        return String.format("%.1f %s", fileSize, units[unitIndex]);
    }
}