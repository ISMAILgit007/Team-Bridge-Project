package com.teambridge.teambridge_backend.service.impl;

import com.teambridge.teambridge_backend.dto.request.UserCreateRequest;
import com.teambridge.teambridge_backend.dto.request.UserUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.UserDTO;
import com.teambridge.teambridge_backend.dto.response.UserCompetenceDTO;
import com.teambridge.teambridge_backend.dto.response.ProjetDTO;
import com.teambridge.teambridge_backend.dto.response.EquipeDTO;
import com.teambridge.teambridge_backend.entity.*;
import com.teambridge.teambridge_backend.exception.*;
import com.teambridge.teambridge_backend.repository.*;
import com.teambridge.teambridge_backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CompetenceRepository competenceRepository;
    private final UserCompetenceRepository userCompetenceRepository;
    private final ProjetRepository projetRepository;
    private final EquipeRepository equipeRepository;
    private final PasswordEncoder passwordEncoder;
    private final HistoriqueService historiqueService;

    @Override
    @Transactional
    public UserDTO createUser(UserCreateRequest request) {
        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException(request.getEmail());
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setTelephone(request.getTelephone());
        user.setAdresse(request.getAdresse());
        user.setRole(request.getRole() != null ? request.getRole() : Role.MEMBRE);
        user.setPoste(request.getPoste());
        user.setBio(request.getBio());
        user.setDateInscription(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        historiqueService.logAction(
                savedUser.getId(),
                TypeAction.CREATE,
                "User",
                savedUser.getId(),
                null,
                "Création de l'utilisateur: " + savedUser.getEmail()
        );

        return convertToDTO(savedUser);
    }

    @Override
    @Transactional
    public UserDTO updateUser(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));

        String oldState = captureUserState(user);

        if (request.getEmail() != null) {
            if (!request.getEmail().equals(user.getEmail()) && userRepository.existsByEmail(request.getEmail())) {
                throw new EmailAlreadyExistsException(request.getEmail());
            }
            user.setEmail(request.getEmail());
        }
        if (request.getNom() != null) user.setNom(request.getNom());
        if (request.getPrenom() != null) user.setPrenom(request.getPrenom());
        if (request.getTelephone() != null) user.setTelephone(request.getTelephone());
        if (request.getAdresse() != null) user.setAdresse(request.getAdresse());
        if (request.getRole() != null) user.setRole(request.getRole());
        if (request.getPoste() != null) user.setPoste(request.getPoste());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getPhotoUrl() != null) user.setPhotoUrl(request.getPhotoUrl());

        User updatedUser = userRepository.save(user);

        historiqueService.logAction(
                updatedUser.getId(),
                TypeAction.UPDATE,
                "User",
                updatedUser.getId(),
                oldState,
                captureUserState(updatedUser)
        );

        return convertToDTO(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));

        // Vérifier que l'utilisateur n'est responsable d'aucun projet actif
        List<Projet> projetsActifs = user.getProjetsResponsable().stream()
                .filter(p -> p.getStatut() != StatutProjet.TERMINE)
                .toList();

        if (!projetsActifs.isEmpty()) {
            throw new BusinessRuleException(
                    "Impossible de supprimer un utilisateur responsable de projets actifs",
                    "USER_HAS_ACTIVE_PROJECTS"
            );
        }

        userRepository.delete(user);

        historiqueService.logAction(
                id,
                TypeAction.DELETE,
                "User",
                id,
                captureUserState(user),
                null
        );
    }

    @Override
    public UserDTO findById(Long id) {
        return userRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
    }

    @Override
    public UserDTO findByEmail(String email) {
        return userRepository.findByEmail(email)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", "email", email));
    }

    @Override
    public List<UserDTO> findAll() {
        return userRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<UserDTO> findAllPaginated(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    @Override
    public List<UserDTO> findByRole(Role role) {
        return userRepository.findByRole(role).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDTO> findByNomContaining(String nom) {
        return userRepository.findByNomContainingIgnoreCase(nom).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addCompetenceToUser(Long userId, Long competenceId, Integer niveau, Integer anneesExperience) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        Competence competence = competenceRepository.findById(competenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Compétence", competenceId));

        // Vérifier si l'utilisateur a déjà cette compétence
        boolean alreadyHas = userCompetenceRepository.findByUser(user).stream()
                .anyMatch(uc -> uc.getCompetence().getId().equals(competenceId));

        if (alreadyHas) {
            throw new BusinessRuleException(
                    "L'utilisateur possède déjà cette compétence",
                    "DUPLICATE_COMPETENCE"
            );
        }

        UserCompetence userCompetence = new UserCompetence();
        userCompetence.setUser(user);
        userCompetence.setCompetence(competence);
        userCompetence.setNiveau(NiveauCompetence.values()[niveau - 1]);
        userCompetence.setAnneesExperience(anneesExperience);

        userCompetenceRepository.save(userCompetence);

        historiqueService.logAction(
                userId,
                TypeAction.UPDATE,
                "UserCompetence",
                userId,
                null,
                "Ajout de la compétence: " + competence.getNom() + " (niveau " + niveau + ")"
        );
    }

    @Override
    @Transactional
    public void removeCompetenceFromUser(Long userId, Long competenceId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        List<UserCompetence> userCompetences = userCompetenceRepository.findByUser(user);
        UserCompetence toRemove = userCompetences.stream()
                .filter(uc -> uc.getCompetence().getId().equals(competenceId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("L'utilisateur ne possède pas cette compétence"));

        userCompetenceRepository.delete(toRemove);

        historiqueService.logAction(
                userId,
                TypeAction.UPDATE,
                "UserCompetence",
                userId,
                null,
                "Suppression de la compétence: " + toRemove.getCompetence().getNom()
        );
    }

    @Override
    public List<UserCompetenceDTO> getUserCompetences(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        return userCompetenceRepository.findByUser(user).stream()
                .map(this::convertToCompetenceDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EquipeDTO> getUserEquipes(Long userId) {
        List<Equipe> equipes = equipeRepository.findEquipesByMembre(userId);
        return equipes.stream()
                .map(this::convertToEquipeDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjetDTO> getUserProjets(Long userId) {
        List<Projet> projets = projetRepository.findProjectsByParticipant(userId);
        return projets.stream()
                .map(this::convertToProjetDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProjetDTO> getUserProjetsResponsable(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        return user.getProjetsResponsable().stream()
                .map(this::convertToProjetDTO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new InvalidCredentialsException("Ancien mot de passe incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        historiqueService.logAction(
                userId,
                TypeAction.UPDATE,
                "User",
                userId,
                null,
                "Changement de mot de passe"
        );
    }

    // Méthodes de conversion
    private UserDTO convertToDTO(User user) {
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
                .build();
    }

    private UserCompetenceDTO convertToCompetenceDTO(UserCompetence uc) {
        return UserCompetenceDTO.builder()
                .id(uc.getId())
                .competenceId(uc.getCompetence().getId())
                .competenceNom(uc.getCompetence().getNom())
                .competenceCategorie(uc.getCompetence().getCategorie())
                .niveau(uc.getNiveau())
                .anneesExperience(uc.getAnneesExperience())
                .commentaire(uc.getCommentaire())
                .niveauLibelle(getNiveauLibelle(uc.getNiveau()))
                .build();
    }

    private ProjetDTO convertToProjetDTO(Projet projet) {
        return ProjetDTO.builder()
                .id(projet.getId())
                .nom(projet.getNom())
                .description(projet.getDescription())
                .statut(projet.getStatut())
                .dateDebut(projet.getDateDebut())
                .dateFinPrevue(projet.getDateFinPrevue())
                .build();
    }

    private EquipeDTO convertToEquipeDTO(Equipe equipe) {
        return EquipeDTO.builder()
                .id(equipe.getId())
                .nom(equipe.getNom())
                .description(equipe.getDescription())
                .departement(equipe.getDepartement())
                .dateCreation(equipe.getDateCreation())
                .build();
    }

    private String getNiveauLibelle(NiveauCompetence niveau) {
        switch (niveau) {
            case DEBUTANT: return "Débutant";
            case INTERMEDIAIRE: return "Intermédiaire";
            case CONFIRME: return "Confirmé";
            case EXPERT: return "Expert";
            default: return niveau.name();
        }
    }

    private String captureUserState(User user) {
        return String.format("{\"nom\":\"%s\",\"prenom\":\"%s\",\"email\":\"%s\",\"role\":\"%s\"}",
                user.getNom(), user.getPrenom(), user.getEmail(), user.getRole());
    }
}