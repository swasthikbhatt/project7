package com.example.project7.service;

import com.example.project7.dto.RegisterRequest;
import com.example.project7.entity.Role;
import com.example.project7.entity.User;
import com.example.project7.repository.RoleRepository;
import com.example.project7.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService
{
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    // See here we are not usng @Autowired and constructor for constructor injection, @RequiredArgsConstructor does this implicitly.

    @Transactional
    public void register(RegisterRequest request)
    {
        // HttpStatus.CONFLICT is status code 409 Conflict. It means the request is valid, but it clashes with data that already exists, here a username that's taken.
        if (userRepository.existsByUsername(request.username())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");

        String encodedPassword = passwordEncoder.encode(request.password()); // raw_password + random salt + secret pepper
        User user = User.builder()
                .username(request.username())
                .password(encodedPassword)
                .build();

        // Whoever register by default they get the ROLE_USER authority.
        Role userRole = roleRepository.findByName("ROLE_USER").orElseThrow(() -> new IllegalStateException("ROLE_USER not found"));
        user.getRoles().add(userRole);

        userRepository.save(user);
    }

    @Transactional
    public void makeAdmin(String username)
    {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseThrow(() -> new IllegalStateException("ROLE_ADMIN not found"));
        user.getRoles().add(adminRole); // saved automatically when the transaction commits
    }
}