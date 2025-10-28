package org.example.profile.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.example.profile.entity.Role;
import org.example.profile.entity.User;
import org.example.profile.entity.enums.RoleName;
import org.example.profile.repository.RoleRepository;
import org.example.profile.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
public class DataInitializer {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        // Khởi tạo Role nếu chưa có
        if (roleRepository.count() == 0) {
            Role customerRole = new Role();
            customerRole.setName(RoleName.CUSTOMER);

            Role adminRole = new Role();
            adminRole.setName(RoleName.ADMIN);

            roleRepository.saveAll(Arrays.asList(customerRole, adminRole));
        }

        // Khởi tạo User nếu chưa có
        if (userRepository.count() == 0) {
            Role customerRole = roleRepository.findByName(RoleName.CUSTOMER).orElse(null);
            Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElse(null);

            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(adminRole);

            User user = new User();
            user.setUsername("user");
            user.setEmail("user@example.com");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setRole(customerRole);

            userRepository.saveAll(Arrays.asList(admin, user));
        }
    }
}
