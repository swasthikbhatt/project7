package com.example.project7.repository;

import com.example.project7.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long>
{
    Optional<User> findByUsername(String username); // used at login
    boolean existsByUsername(String username); // used at registration
}