package com.example.project7.service;

import com.example.project7.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/*
It's how Spring Security finds a user in your database at login. Spring Security doesn't know your tables, so you tell it: "given a username, here's how to get the user."
client sends john / john12345
   → Spring Security calls loadUserByUsername("john")
   → findByUsername runs a query on users_info (and loads roles)
   → returns your User
   → Spring Security calls passwordEncoder.matches("john12345", user.getPassword())
   → checks the four account flags
   → login succeeds or fails
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService
{
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username)
    {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }
}