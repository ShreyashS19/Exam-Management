package com.ems.init;

import com.ems.entity.Role;
import com.ems.entity.User;
import com.ems.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create super admin if not exists
        if (userRepository.findByUsername("superadmin").isEmpty()) {
            User superAdmin = User.builder()
                    .username("superadmin")
                    .email("superadmin@ems.com")
                    .password(passwordEncoder.encode("Super@123"))
                    .firstName("Super")
                    .lastName("Admin")
                    .displayName("Super Admin")
                    .role(Role.SUPERADMIN)
                    .mustChangePassword(false)
                    .build();
            userRepository.save(superAdmin);
            log.info("=== Super Admin created: username=superadmin, password=Super@123 ===");
        }

        // Create default admin if not exists
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@exam.com")
                    .password(passwordEncoder.encode("Admin@123"))
                    .firstName("Admin")
                    .lastName("User")
                    .displayName("Admin User")
                    .role(Role.ADMIN)
                    .mustChangePassword(false)
                    .build();
            userRepository.save(admin);
            log.info("=== Default Admin created: username=admin, password=Admin@123 ===");
        }
    }
}
