package com.example.project7.controller;

import com.example.project7.dto.RegisterRequest;
import com.example.project7.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("app")
public class AuthController
{
    private final AuthService authService;

    @GetMapping("/home")
    public String home()
    {
        return "Welcome...";
    }

    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegisterRequest request)
    {
        authService.register(request);
        return Map.of("message", "User " + request.username() + " registered successfully");
    }

    @GetMapping("/me") // any logged-in user
    public String me(Authentication authentication)
    {
        return "Logged in as " + authentication.getName() + " : " + authentication.getAuthorities();
    }

    @GetMapping("/admin/hello") // ROLE_ADMIN only
    public String admin()
    {
        return "Hello admin";
    }
}