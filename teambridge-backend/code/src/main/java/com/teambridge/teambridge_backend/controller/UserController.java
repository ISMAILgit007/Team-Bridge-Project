package com.teambridge.teambridge_backend.controller;

import com.teambridge.teambridge_backend.dto.request.UserCreateRequest;
import com.teambridge.teambridge_backend.dto.request.UserUpdateRequest;
import com.teambridge.teambridge_backend.dto.response.UserDTO;
import com.teambridge.teambridge_backend.dto.response.UserCompetenceDTO;
import com.teambridge.teambridge_backend.entity.NiveauCompetence;
import com.teambridge.teambridge_backend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Liste tous les utilisateurs")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/paginated")
    @Operation(summary = "Liste paginée des utilisateurs")
    public ResponseEntity<Page<UserDTO>> getUsersPaginated(
            @PageableDefault(size = 20, sort = "nom") Pageable pageable) {
        return ResponseEntity.ok(userService.findAllPaginated(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupère un utilisateur par son ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Récupère un utilisateur par son email")
    public ResponseEntity<UserDTO> getUserByEmail(@PathVariable String email) {
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    @GetMapping("/role/{role}")
    @Operation(summary = "Liste les utilisateurs par rôle")
    public ResponseEntity<List<UserDTO>> getUsersByRole(@PathVariable String role) {
        return ResponseEntity.ok(userService.findByRole(com.teambridge.teambridge_backend.entity.Role.valueOf(role)));
    }

    @GetMapping("/search")
    @Operation(summary = "Recherche des utilisateurs par nom")
    public ResponseEntity<List<UserDTO>> searchUsers(@RequestParam String nom) {
        return ResponseEntity.ok(userService.findByNomContaining(nom));
    }

    @PostMapping
    @Operation(summary = "Crée un nouvel utilisateur")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserDTO createdUser = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifie un utilisateur")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime un utilisateur")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    // Gestion des compétences
    @GetMapping("/{userId}/competences")
    @Operation(summary = "Liste les compétences d'un utilisateur")
    public ResponseEntity<List<UserCompetenceDTO>> getUserCompetences(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserCompetences(userId));
    }

    @PostMapping("/{userId}/competences/{competenceId}")
    @Operation(summary = "Ajoute une compétence à un utilisateur")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Void> addCompetenceToUser(
            @PathVariable Long userId,
            @PathVariable Long competenceId,
            @RequestParam Integer niveau,
            @RequestParam(required = false) Integer anneesExperience) {
        userService.addCompetenceToUser(userId, competenceId, niveau, anneesExperience);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/{userId}/competences/{competenceId}")
    @Operation(summary = "Supprime une compétence d'un utilisateur")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> removeCompetenceFromUser(
            @PathVariable Long userId,
            @PathVariable Long competenceId) {
        userService.removeCompetenceFromUser(userId, competenceId);
        return ResponseEntity.noContent().build();
    }

    // Gestion des projets
    @GetMapping("/{userId}/projets")
    @Operation(summary = "Liste les projets d'un utilisateur")
    public ResponseEntity<List<com.teambridge.teambridge_backend.dto.response.ProjetDTO>> getUserProjets(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserProjets(userId));
    }

    @GetMapping("/{userId}/projets/responsable")
    @Operation(summary = "Liste les projets dont l'utilisateur est responsable")
    public ResponseEntity<List<com.teambridge.teambridge_backend.dto.response.ProjetDTO>> getUserProjetsResponsable(
            @PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserProjetsResponsable(userId));
    }

    // Gestion des équipes
    @GetMapping("/{userId}/equipes")
    @Operation(summary = "Liste les équipes d'un utilisateur")
    public ResponseEntity<List<com.teambridge.teambridge_backend.dto.response.EquipeDTO>> getUserEquipes(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserEquipes(userId));
    }

    // Gestion du mot de passe
    @PostMapping("/{userId}/change-password")
    @Operation(summary = "Change le mot de passe d'un utilisateur")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> changePassword(
            @PathVariable Long userId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        userService.changePassword(userId, oldPassword, newPassword);
        return ResponseEntity.noContent().build();
    }
}