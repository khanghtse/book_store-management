package com.example.book_store_management.services;

import com.example.book_store_management.entities.Role;
import com.example.book_store_management.entities.User;
import com.example.book_store_management.repositories.IRoleRepository;
import com.example.book_store_management.repositories.IUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataInitializationService implements CommandLineRunner {

    private final IUserService userService;
    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        initRoles();
        initUsers();
    }

    private void initRoles() {
        if (roleRepository.count() == 0) {
            roleRepository.saveAll(List.of(
               Role.builder()
                       .roleName("ADMIN")
                       .build(),
//                    Role.builder()
//                            .roleName("STAFF")
//                            .build(),
                    Role.builder()
                            .roleName("MEMBER")
                            .build()
            ));
            System.out.println("Roles are initialized.");
        } else {
            log.info("Roles are already initialized.");
        }
    }

    private void initUsers() {
        if (userRepository.count() == 0) {
            Role adminRole = roleRepository.findById(1L)
                    .orElseThrow(() -> new RuntimeException("Role not found: "));
            User initialAdmin = User.builder()
                            .fullName("Admin")
                            .email("4p2m0@example.com")
                                    .phoneNumber("0123456789")
                                            .address("Ha Noi")
                                                    .active(true)
                    .password(passwordEncoder.encode("12345"))
                    .role(adminRole)
                                                            .build();
            userRepository.save(initialAdmin);
            System.out.println("Users are initialized.");
        } else {
            log.info("Users are already initialized.");
        }
    }
}
