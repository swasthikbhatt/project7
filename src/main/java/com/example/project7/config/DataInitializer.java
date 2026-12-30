package com.example.project7.config;

import com.example.project7.entity.Role;
import com.example.project7.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedRoles(RoleRepository roleRepository) {
        return args -> {
            for (String name : List.of("ROLE_USER", "ROLE_ADMIN")) {
                if (roleRepository.findByName(name).isEmpty()) {
                    roleRepository.save(Role.builder().name(name).build());
                }
            }
        };
    }
}