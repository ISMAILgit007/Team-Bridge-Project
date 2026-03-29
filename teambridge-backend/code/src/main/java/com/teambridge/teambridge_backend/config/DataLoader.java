package com.teambridge.teambridge_backend.config;

import com.teambridge.teambridge_backend.entity.User;
import com.teambridge.teambridge_backend.entity.Role;
import com.teambridge.teambridge_backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        // Créer un admin par défaut si la base est vide
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setEmail("admin@teambridge.com");
            admin.setPassword("$2a$10$..."); // À hasher plus tard
            admin.setNom("Admin");
            admin.setPrenom("Super");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("✅ Admin créé !");
        }
    }
}