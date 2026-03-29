package com.teambridge.teambridge_backend.service;

import com.teambridge.teambridge_backend.dto.request.UserCreateRequest;
import com.teambridge.teambridge_backend.dto.request.UserUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.UserDTO;
import com.teambridge.teambridge_backend.dto.response.UserCompetenceDTO;
import com.teambridge.teambridge_backend.dto.response.ProjetDTO;
import com.teambridge.teambridge_backend.dto.response.EquipeDTO;
import com.teambridge.teambridge_backend.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    // CRUD de base
    UserDTO createUser(UserCreateRequest request);
    UserDTO updateUser(Long id, UserUpdateRequest request);
    void deleteUser(Long id);
    UserDTO findById(Long id);
    UserDTO findByEmail(String email);
    List<UserDTO> findAll();
    Page<UserDTO> findAllPaginated(Pageable pageable);

    // Recherches spécifiques
    List<UserDTO> findByRole(Role role);
    List<UserDTO> findByNomContaining(String nom);

    // Gestion des compétences
    void addCompetenceToUser(Long userId, Long competenceId, Integer niveau, Integer anneesExperience);
    void removeCompetenceFromUser(Long userId, Long competenceId);
    List<UserCompetenceDTO> getUserCompetences(Long userId);

    // Gestion des équipes
    List<EquipeDTO> getUserEquipes(Long userId);

    // Gestion des projets
    List<ProjetDTO> getUserProjets(Long userId);
    List<ProjetDTO> getUserProjetsResponsable(Long userId);

    // Utilitaires
    boolean existsByEmail(String email);
    void changePassword(Long userId, String oldPassword, String newPassword);
}