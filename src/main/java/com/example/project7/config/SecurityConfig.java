package com.example.project7.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Pepper: you provide it. Salt: you don't, because the encoder creates it for every encode() call.
@Configuration
public class SecurityConfig
{
    /** BCryptPasswordEncoder use salt only, no pepper. BCryptPasswordEncoder creates a random salt on each encode() call and stores it inside the hash.
     *  That's fine for your project. If you want pepper too, use the Pbkdf2PasswordEncoder bean with app.pepper shown earlier.
     */
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

    // This use both salt and pepper.
    @Bean
    public PasswordEncoder passwordEncoder(@Value("${app.pepper}") String pepper)
    {
        return new Pbkdf2PasswordEncoder(
                pepper,   // secret from the server
                16,       // salt length in bytes (salt is generated for you)
                600_000,  // iterations
                Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception
    {
        http.csrf(csrf -> csrf.disable()) // only for testing with Postman/curl
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/register", "/error").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}