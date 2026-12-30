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
        if (userRepository.existsByUsername(request.username())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");

        Role userRole = roleRepository.findByName("ROLE_USER").orElseThrow(() -> new IllegalStateException("ROLE_USER not found"));

        String encodedPassword = passwordEncoder.encode(request.password()); // raw_password + random salt + secret pepper
        User user = User.builder()
                .username(request.username())
                .password(encodedPassword)
                .build();
        user.getRoles().add(userRole);
        userRepository.save(user);
    }
}