package com.example.project7.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;


/* Encryption is two-way: data can be decrypted with a key
   Using the same key for both directions is only symmetric encryption. Asymmetric encryption uses a public key to encrypt and a private key to decrypt. Both are reversible.

   But do we need to know the actual raw password? No need
   We never need the original raw password back, so we don't encrypt it.
   We hash it (one-way). At login, the typed password is checked against the stored hash. In Spring Security, BCrypt does this:
   @Bean public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

   String hash = passwordEncoder.encode("john123");   // at registration get hash and store in DB
   passwordEncoder.matches("john123", hash);          // at login: true
   BCrypt adds a random salt, so encoding john123 twice gives two different hashes. That's why you must use matches(), never encode(typed).equals(hash).

   matches(rawPassword, storedHash) does the hashing and the comparison for you:
   It reads the salt and cost from storedHash.
   It hashes rawPassword with those same values.
   It compares the new hash with the stored one and returns true or false.

   Unlike SHA-256 which is a fast alogorithm,BCryptPasswordEncoder is intentionaly slow, which makes guessing passwords from a leaked database much harder. Fast hashes like plain SHA-256 aren't suitable for passwords.
 */
@Entity
@Table(name = "users_info", schema = "user_data")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
@Setter
public class User implements UserDetails // so Spring Security can use your entity directly.
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "user_name", nullable = false, unique = true) // username is mandatory and should be unique during login.
    private String username;

    @Column(name = "user_password", nullable = false) // password is mandatory to login.
    private String password;

    /*
    +-----------------------+------------------------+----------------------------------+-----------------------------+
    | Field                 | Question it answers    | Example when false               | Exception                   |
    +-----------------------+------------------------+----------------------------------+-----------------------------+
    | accountNonExpired     | Is account valid?      | Course subscription access ended | AccountExpiredException     |
    +-----------------------+------------------------+----------------------------------+-----------------------------+
    | accountNonLocked      | Is account unlocked?   | 5 wrong passwords                | LockedException             |
    +-----------------------+------------------------+----------------------------------+-----------------------------+
    | credentialsNonExpired | Is password fresh?     | 90-day password expired          | CredentialsExpiredException |
    +-----------------------+------------------------+----------------------------------+-----------------------------+
    | enabled               | Is account on?         | Banned / not verified            | DisabledException           |
    +-----------------------+------------------------+----------------------------------+-----------------------------+
     */
    @Builder.Default
    @Column(name = "account_non_expired")
    private boolean accountNonExpired = true;

    @Builder.Default
    @Column(name = "account_non_locked")
    private boolean accountNonLocked = true;

    @Builder.Default
    @Column(name = "credentials_non_expired")
    private boolean credentialsNonExpired = true;

    @Builder.Default // @Builder.Default: without it, User.builder() ignores = true and sets false, so the user would be disabled.
    @Column(name = "enabled")
    private boolean enabled = true; // By default, true but if user violates any platform policy make it false i.e. not deleting just updating the user.

    /* By default, @ManyToMany is lazy: Hibernate loads the user first and fetches the roles only when you first touch them. That needs an open database session.
       With lazy loading, login goes like this:
       User user = userRepository.findByUsername("john"); // loads only users_info
       // session closes here
       user.getAuthorities(); // reads roles -> no session -> LazyInitializationException
       Spring Security often reads the authorities after the Hibernate session has closed, so lazy loading can throw LazyInitializationException.

       Option 1: EAGER. Roles are loaded every time a user is loaded, anywhere in your app.
       @ManyToMany(fetch = FetchType.EAGER)
       private Set<Role> roles = new HashSet<>();

       Option 2: stay lazy, and load roles only in the login query.
       // in User.java
       @ManyToMany   // lazy by default
       private Set<Role> roles = new HashSet<>();
       public interface UserRepository extends JpaRepository<User, Long>
       {
            @EntityGraph(attributePaths = "roles") // fetch roles along with the user
            Optional<User> findByUsername(String username);
        }
     */
    /* Why are we writing @ManyToMany on User.java can we do it in Role.java?
       Yes, you can, and the database gets the same user_roles table either way. We put it on User because of how you use it:
       at login, Spring Security has a user and needs that user's roles, so user.getRoles() is the natural direction.
       If @ManyToMany were only on Role (as role.getUsers()), User would have no roles field, and getAuthorities() would need a separate repository query.

        +-------------+------------------+----------------+-------------------------+
        | Column Name | References       | Key            | FK Constraint Name      |
        +-------------+------------------+----------------+-------------------------+
        | user_id     | User entity's ID | FK, part of PK | user_roles_user_id_fk   |
        +-------------+------------------+----------------+-------------------------+
        | role_id     | Role entity's ID | FK, part of PK | user_roles_role_id_fk   |
        +-------------+------------------+----------------+-------------------------+
     */
    @Builder.Default
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles_join_table", // This is the join table with 2 foreign key user_id and role_id and one composite primary key as (user_id, role_id).
            schema = "user_data",
            joinColumns = @JoinColumn(
                    name = "user_id_composite_key", // column in join table
                    referencedColumnName = "user_id", // column in users table
                    foreignKey = @ForeignKey(name = "user_roles_join_table_user_id_fk")),
            inverseJoinColumns = @JoinColumn(
                    name = "role_id_composite_key", // column in join table
                    referencedColumnName = "role_id", // column in roles table
                    foreignKey = @ForeignKey(name = "user_roles_join_table_role_id_fk")))
    private Set<Role> roles = new HashSet<>();

    // ROLES is like ADMIN, USER
    // Authorities is like permission : ROLE=USER has 2 permissions READ and READ_ALL, ROLE=ADMIN has 4 permissions WRITE and UPDATE, DELETE, DELETE_ALL
    // Now userA has 2 Roles ADMIN & USER now he has 6 authorities = [READ, READ_ALL, WRITE, UPDATE, DELETE, DELETE_ALL]
    // Return GrantedAuthority i.e all authorities of a User.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities()
    {
        return roles.stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .toList(); // [ROLE_USER, ROLE_ADMIN]  -> two SimpleGrantedAuthority objects
    }
}