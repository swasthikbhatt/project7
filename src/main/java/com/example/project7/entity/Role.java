package com.example.project7.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "roles_info", schema = "user_data")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class Role
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id")
    private Long id;

    @Column(name = "role_name", nullable = false, unique = true) // Prefix: store names as ROLE_ADMIN, so hasRole("ADMIN") matches. did not get it
    private String name; // e.g. ROLE_USER, ROLE_ADMIN

    @PrePersist
    @PreUpdate
    private void addPrefix()
    {
        name = name.trim().toUpperCase(java.util.Locale.ROOT);
        if (!name.startsWith("ROLE_")) name = "ROLE_" + name;
    }
}