package com.teambridge.teambridge_backend.service.impl;

import com.teambridge.teambridge_backend.dto.request.EquipeCreateRequest;
import com.teambridge.teambridge_backend.dto.request.EquipeUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.EquipeDTO;
import com.teambridge.teambridge_backend.dto.response.MembreEquipeDTO;
import com.teambridge.teambridge_backend.dto.response.EquipeStatsDTO;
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
public class EquipeServiceImpl implements EquipeService {

    private final EquipeRepository equipeRepository;
    private final UserRepository userRepository;
    private final ProjetRepository projetRepository;
    private final HistoriqueService historiqueService;

    @Override
    @Transactional
    public EquipeDTO createEquipe(EquipeCreateRequest request) {
        if (equipeRepository.existsByNom(request.getNom())) {
            throw new BusinessRuleException("Une équipe avec ce nom existe déjà", "DUPLICATE_NAME");
        }

        User chef = null;
        if (request.getChefId() != null) {
            chef = userRepository.findById(request.getChefId())
                    .orElseThrow(() -> new ResourceNotFoundException("Chef", request.getChefId()));
        }

        Equipe equipe = new Equipe();
        equipe.setNom(request.getNom());
        equipe.setDescription(request.getDescription());
        equipe.setDepartement(request.getDepartement());
        equipe.setChef(chef);

        Equipe savedEquipe = equipeRepository.save(equipe);

        if (request.getMembresIds() != null) {
            for (Long userId : request.getMembresIds()) {
                User membre = userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Membre", userId));
                savedEquipe.getMembres().add(membre);
            }
            equipeRepository.save(savedEquipe);
        }

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.CREATE,
                "Equipe",
                savedEquipe.getId(),
                null,
                "Création de l'équipe: " + savedEquipe.getNom()
        );

        return convertToDTO(savedEquipe);
    }

    @Override
    @Transactional
    public EquipeDTO updateEquipe(Long id, EquipeUpdateRequest request) {
        Equipe equipe = equipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Équipe", id));

        if (request.getNom() != null) equipe.setNom(request.getNom());
        if (request.getDescription() != null) equipe.setDescription(request.getDescription());
        if (request.getDepartement() != null) equipe.setDepartement(request.getDepartement());

        Equipe updatedEquipe = equipeRepository.save(equipe);

        return convertToDTO(updatedEquipe);
    }

    @Override
    @Transactional
    public void deleteEquipe(Long id) {
        Equipe equipe = equipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Équipe", id));

        boolean hasActiveProjects = equipe.getProjets().stream()
                .anyMatch(p -> p.getStatut() != StatutProjet.TERMINE);

        if (hasActiveProjects) {
            throw new BusinessRuleException(
                    "Impossible de supprimer une équipe avec des projets actifs",
                    "EQUIPE_HAS_ACTIVE_PROJECTS"
            );
        }

        equipeRepository.delete(equipe);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.DELETE,
                "Equipe",
                id,
                null,
                "Suppression de l'équipe: " + equipe.getNom()
        );
    }

    @Override
    public EquipeDTO findById(Long id) {
        return equipeRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Équipe", id));
    }

    @Override
    public List<EquipeDTO> findAll() {
        return equipeRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void addMembre(Long equipeId, Long userId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Équipe", equipeId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        if (equipe.getMembres().contains(user)) {
            throw new BusinessRuleException("L'utilisateur est déjà membre", "USER_ALREADY_MEMBER");
        }

        equipe.getMembres().add(user);
        equipeRepository.save(equipe);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.MEMBER_ADDED,
                "Equipe",
                equipeId,
                null,
                "Ajout du membre: " + user.getEmail()
        );
    }

    @Override
    @Transactional
    public void removeMembre(Long equipeId, Long userId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Équipe", equipeId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        if (equipe.getChef() != null && equipe.getChef().getId().equals(userId)) {
            throw new BusinessRuleException("Impossible de retirer le chef de l'équipe", "CANNOT_REMOVE_CHEF");
        }

        if (!equipe.getMembres().contains(user)) {
            throw new BusinessRuleException("L'utilisateur n'est pas membre", "USER_NOT_MEMBER");
        }

        equipe.getMembres().remove(user);
        equipeRepository.save(equipe);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.MEMBER_REMOVED,
                "Equipe",
                equipeId,
                null,
                "Retrait du membre: " + user.getEmail()
        );
    }

    @Override
    @Transactional
    public void setChef(Long equipeId, Long userId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Équipe", equipeId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", userId));

        if (!equipe.getMembres().contains(user)) {
            throw new BusinessRuleException("Le chef doit être membre de l'équipe", "CHEF_NOT_MEMBER");
        }

        equipe.setChef(user);
        equipeRepository.save(equipe);

        historiqueService.logAction(
                getCurrentUserId(),
                TypeAction.UPDATE,
                "Equipe",
                equipeId,
                null,
                "Nouveau chef: " + user.getEmail()
        );
    }

    @Override
    public List<MembreEquipeDTO> getMembres(Long equipeId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Équipe", equipeId));

        return equipe.getMembres().stream()
                .map(this::convertToMembreDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EquipeDTO> findByChef(Long chefId) {
        User chef = userRepository.findById(chefId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", chefId));

        return equipeRepository.findByChef(chef).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EquipeDTO> findByMembre(Long userId) {
        return equipeRepository.findEquipesByMembre(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EquipeDTO> findByDepartement(String departement) {
        return equipeRepository.findByDepartement(departement).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EquipeDTO> findEquipesSansChef() {
        return equipeRepository.findByChefIsNull().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EquipeStatsDTO getEquipeStats(Long equipeId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new ResourceNotFoundException("Équipe", equipeId));

        long nbProjetsActifs = equipe.getProjets().stream()
                .filter(p -> p.getStatut() == StatutProjet.EN_COURS)
                .count();

        int nbTachesTerminees = equipe.getProjets().stream()
                .flatMap(p -> p.getTaches().stream())
                .filter(t -> t.getStatut() == StatutTache.TERMINEE)
                .collect(Collectors.toList()).size();

        List<String> competences = equipe.getMembres().stream()
                .flatMap(m -> m.getUserCompetences().stream())
                .map(uc -> uc.getCompetence().getNom())
                .distinct()
                .collect(Collectors.toList());

        Map<String, Integer> repartitionRoles = equipe.getMembres().stream()
                .collect(Collectors.groupingBy(
                        m -> m.getRole().name(),
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));

        return EquipeStatsDTO.builder()
                .equipeId(equipeId)
                .equipeNom(equipe.getNom())
                .nbMembres(equipe.getMembres() != null ? equipe.getMembres().size() : 0)
                .nbProjets(equipe.getProjets() != null ? equipe.getProjets().size() : 0)
                .nbProjetsActifs((int) nbProjetsActifs)
                .nbTachesTerminees(nbTachesTerminees)
                .competences(competences)
                .repartitionRoles(repartitionRoles)
                .build();
    }

    private EquipeDTO convertToDTO(Equipe equipe) {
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
                .build();
    }

    private MembreEquipeDTO convertToMembreDTO(User user) {
        return MembreEquipeDTO.builder()
                .id(user.getId())
                .nom(user.getNom())
                .prenom(user.getPrenom())
                .email(user.getEmail())
                .role(user.getRole())
                .poste(user.getPoste())
                .build();
    }

    private Long getCurrentUserId() {
        return 1L;
    }
}