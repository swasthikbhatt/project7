package com.example.project7.repository;

import com.example.project7.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long>
{
    Optional<Role> findByName(String name); // e.g. "ROLE_USER", It's needed when you register a user. You have the role's name, "ROLE_USER", but to add a row to user_roles, Hibernate needs the existing Role entity with its role_id. findByName fetches it.
}