package com.teambridge.teambridge_backend.service.impl;

import com.teambridge.teambridge_backend.dto.request.CompetenceCreateRequest;
import com.teambridge.teambridge_backend.dto.request.CompetenceUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.CompetenceDTO;
import com.teambridge.teambridge_backend.dto.response.UserDTO;
import com.teambridge.teambridge_backend.dto.response.CategorieStatDTO;
import com.teambridge.teambridge_backend.entity.*;
import com.teambridge.teambridge_backend.exception.*;
import com.teambridge.teambridge_backend.repository.*;
import com.teambridge.teambridge_backend.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompetenceServiceImpl implements CompetenceService {

    private final CompetenceRepository competenceRepository;
    private final UserCompetenceRepository userCompetenceRepository;
    private final UserRepository userRepository;
    private final HistoriqueService historiqueService;

    @Override
    @Transactional
    public CompetenceDTO createCompetence(CompetenceCreateRequest request) {
        if (competenceRepository.findByNom(request.getNom()).isPresent()) {
            throw new BusinessRuleException("Une compétence avec ce nom existe déjà", "DUPLICATE_NAME");
        }

        Competence competence = new Competence();
        competence.setNom(request.getNom());
        competence.setDescription(request.getDescription());
        competence.setCategorie(request.getCategorie());

        Competence savedCompetence = competenceRepository.save(competence);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.CREATE,
                "Competence",
                savedCompetence.getId(),
                null,
                "Création de la compétence: " + savedCompetence.getNom()
        );

        return convertToDTO(savedCompetence);
    }

    @Override
    @Transactional
    public CompetenceDTO updateCompetence(Long id, CompetenceUpdateRequest request) {
        Competence competence = competenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compétence", id));

        if (request.getNom() != null) {
            if (!request.getNom().equals(competence.getNom())
                    && competenceRepository.findByNom(request.getNom()).isPresent()) {
                throw new BusinessRuleException("Une compétence avec ce nom existe déjà", "DUPLICATE_NAME");
            }
            competence.setNom(request.getNom());
        }
        if (request.getDescription() != null) competence.setDescription(request.getDescription());
        if (request.getCategorie() != null) competence.setCategorie(request.getCategorie());

        Competence updatedCompetence = competenceRepository.save(competence);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.UPDATE,
                "Competence",
                id,
                null,
                "Mise à jour de la compétence: " + updatedCompetence.getNom()
        );

        return convertToDTO(updatedCompetence);
    }

    @Override
    @Transactional
    public void deleteCompetence(Long id) {
        Competence competence = competenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compétence", id));

        long utilisateursCount = userCompetenceRepository.findByCompetence(competence).size();
        if (utilisateursCount > 0) {
            throw new BusinessRuleException(
                    "Impossible de supprimer une compétence utilisée par " + utilisateursCount + " utilisateur(s)",
                    "COMPETENCE_IN_USE"
            );
        }

        competenceRepository.delete(competence);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.DELETE,
                "Competence",
                id,
                null,
                "Suppression de la compétence: " + competence.getNom()
        );
    }

    @Override
    public CompetenceDTO findById(Long id) {
        return competenceRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Compétence", id));
    }

    @Override
    public CompetenceDTO findByNom(String nom) {
        return competenceRepository.findByNom(nom)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Compétence", "nom", nom));
    }

    @Override
    public List<CompetenceDTO> findAll() {
        return competenceRepository.findAllOrderByNom().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CompetenceDTO> findByCategorie(String categorie) {
        return competenceRepository.findByCategorie(categorie).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CompetenceDTO> getCompetencesDisponibles() {
        List<Competence> allCompetences = competenceRepository.findAll();
        List<Competence> usedCompetences = userCompetenceRepository.findAll().stream()
                .map(UserCompetence::getCompetence)
                .distinct()
                .collect(Collectors.toList());

        List<Competence> disponibles = allCompetences.stream()
                .filter(c -> !usedCompetences.contains(c))
                .collect(Collectors.toList());

        return disponibles.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CategorieStatDTO> getStatsByCategorie() {
        List<Competence> competences = competenceRepository.findAll();

        Map<String, Long> stats = competences.stream()
                .collect(Collectors.groupingBy(
                        c -> c.getCategorie() != null ? c.getCategorie() : "Non catégorisé",
                        Collectors.counting()
                ));

        return stats.entrySet().stream()
                .map(entry -> CategorieStatDTO.builder()
                        .categorie(entry.getKey())
                        .nombre(entry.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDTO> findUsersByCompetence(Long competenceId, NiveauCompetence niveauMin) {
        Competence competence = competenceRepository.findById(competenceId)
                .orElseThrow(() -> new ResourceNotFoundException("Compétence", competenceId));

        List<User> users = userCompetenceRepository.findUsersWithCompetence(competenceId, niveauMin);
        return users.stream()
                .map(this::convertToUserDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CompetenceDTO> getCompetencesRecommandees(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        List<UserCompetence> userCompetences = userCompetenceRepository.findByUser(user);
        List<Competence> userCompetenceList = userCompetences.stream()
                .map(UserCompetence::getCompetence)
                .collect(Collectors.toList());

        // Recommander des compétences basées sur les catégories des compétences existantes
        List<String> categories = userCompetenceList.stream()
                .map(Competence::getCategorie)
                .filter(c -> c != null && !c.isEmpty())
                .distinct()
                .collect(Collectors.toList());

        if (categories.isEmpty()) {
            return List.of();
        }

        List<Competence> recommandations = competenceRepository.findByCategorieIn(categories).stream()
                .filter(c -> !userCompetenceList.contains(c))
                .limit(5)
                .collect(Collectors.toList());

        return recommandations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Méthodes de conversion
    private CompetenceDTO convertToDTO(Competence competence) {
        long nbUsers = userCompetenceRepository.findByCompetence(competence).size();

        return CompetenceDTO.builder()
                .id(competence.getId())
                .nom(competence.getNom())
                .description(competence.getDescription())
                .categorie(competence.getCategorie())
                .nbUtilisateurs((int) nbUsers)
                .build();
    }

    private UserDTO convertToUserDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .role(user.getRole())
                .poste(user.getPoste())
                .build();
    }

    private Long getCurrentUserId() {
        return 1L;
    }
}