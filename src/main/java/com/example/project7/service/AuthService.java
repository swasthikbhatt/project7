package com.example.project7.service;

import com.example.project7.dto.ChangePasswordRequest;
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

    /*
    Use 400 for	Example
    Missing required field	No username
    Failed validation	Password shorter than 8 characters
    Passwords don't match	new_password and confirm_new_password differ
    Broken JSON	Missing comma or bracket
    Wrong data type	/users/abc when the id must be a number
    A value that breaks your rule	Old password is wrong, or new password is the same as the old one

    Spring returns 400 automatically for broken JSON, wrong types and @Valid failures. You throw it yourself for rules only your code can check, such as the old password.

    When another code fits better:

    Code	Use when	                    Example
    401	    Not logged in, or wrong login	Wrong Basic Auth password
    403	    Logged in but not allowed	    A normal user calls an admin URL
    404	    The thing doesn't exist	        User not found
    409	    Clashes with existing data	    Username already taken
    500	    The server's fault	            ROLE_USER missing in the database
     */
    @Transactional
    public void changePassword(String username, ChangePasswordRequest request)
    {
        User user = findUser(username);

        if (!passwordEncoder.matches(request.oldPassword(), user.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Old password is incorrect"); // 400

        if (passwordEncoder.matches(request.newPassword(), user.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be different"); // 400

        user.setPassword(passwordEncoder.encode(request.newPassword())); // No need to save it will be saved automatically because of @Transactional.
    }

    /*
    Without the property(server.error.include-message=always), you can't tell why it failed:
        {
            "status": 404,
            "error": "Not Found",
            "path": "/api/admin/users/abc/make-admin"
        }
    (Your setup may show "message": "No message available", as in your earlier 400.)

    With the property(server.error.include-message=always), you can:
        {
            "status": 404,
            "error": "Not Found",
            "message": "User not found",
            "path": "/api/admin/users/abc/make-admin"
        }
     */
    private User findUser(String username)
    {
        return userRepository.findByUsername(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")); // 404
    }

    private Role findRole(String name)
    {
        return roleRepository.findByName(name).orElseThrow(() -> new IllegalStateException(name + " not found"));
    }
}