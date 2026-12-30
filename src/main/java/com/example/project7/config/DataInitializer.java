package com.example.project7.config;

import com.example.project7.entity.Role;
import com.example.project7.entity.User;
import com.example.project7.repository.RoleRepository;
import com.example.project7.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class DataInitializer
{
    @Bean
    CommandLineRunner seedRoles(RoleRepository roleRepository)
    {
        return args -> {
            for (String name : List.of("ROLE_USER", "ROLE_ADMIN")) {
                if (roleRepository.findByName(name).isEmpty()) {
                    roleRepository.save(Role.builder().name(name).build());
                }
            }
        };
    }

    @Bean
    CommandLineRunner seedData(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder, @Value("${app.admin.username}") String adminUsername, @Value("${app.admin.password}") String adminPassword)
    {
        return args ->
        {
            // Add Roles initially otherwise user registration will fail as while registration we are fetching ROLE_USER Role and assigning to the registered user.
            for (String name : List.of("ROLE_USER", "ROLE_ADMIN"))
                if (roleRepository.findByName(name).isEmpty()) roleRepository.save(Role.builder().name(name).build());

            // use the command line runner only for the first admin. Someone has to exist before anyone can grant admin rights. After that, an existing admin can promote other users through an admin-only endpoint.
            if (!userRepository.existsByUsername(adminUsername))
            {
                User admin = User.builder()
                        .username(adminUsername)
                        .password(passwordEncoder.encode(adminPassword))
                        .build();
                admin.getRoles().add(roleRepository.findByName("ROLE_USER").orElseThrow());
                admin.getRoles().add(roleRepository.findByName("ROLE_ADMIN").orElseThrow());
                userRepository.save(admin);
            }
        };
    }
}