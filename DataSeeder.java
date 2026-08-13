package com.trek.config;

import com.trek.entity.Role;
import com.trek.entity.User;
import com.trek.repository.RoleRepository;
import com.trek.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedRoles();
        seedAdminUser();
    }

    private void seedRoles() {
        for (Role.ERole roleEnum : Role.ERole.values()) {
            if (roleRepository.findByName(roleEnum).isEmpty()) {
                roleRepository.save(Role.builder().name(roleEnum).build());
                log.info("[Seed] Created role: {}", roleEnum);
            }
        }
    }

    private void seedAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            Role adminRole = roleRepository.findByName(Role.ERole.ROLE_ADMIN)
                .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found"));
            Role userRole = roleRepository.findByName(Role.ERole.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("ROLE_USER not found"));

            User admin = User.builder()
                .username("admin")
                .email("admin@trekv2.io")
                .password(passwordEncoder.encode("admin123"))
                .roles(Set.of(adminRole, userRole))
                .build();

            userRepository.save(admin);
            log.info("[Seed] Created admin user (username=admin, password=admin123)");
        }
    }
}
