package com.example.project7.controller;

import com.example.project7.dto.ChangePasswordRequest;
import com.example.project7.dto.RegisterRequest;
import com.example.project7.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

// Stateless: the server keeps no login session.
// A browser may still cache the Basic Auth password and resend it automatically.
@RestController
@RequiredArgsConstructor
@RequestMapping("api")
public class AuthController
{
    private final AuthService authService;

    // http://localhost:8081/api/auth/register (Select no auth in authentication tab)
    @PostMapping("/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegisterRequest request)
    {
        authService.register(request);
        return Map.of("message", "User " + request.username() + " registered successfully");
    }

    /* This is the stateless authentication, where server does not remember the login.
       Each URL with your username and password attached. Spring checks them before running that method.

       There's no token in your project. Stateless doesn't require one.

       Stateless only means the server doesn't remember you, so every request must carry proof of who you are. That proof can be different things:

       Method	    Proof sent with every request	Stateless?
       Basic Auth   (yours)	username and password	yes
       JWT	        token	                        yes

       Yours:  Authorization: Basic am9objpqb2huMTIzNDU=   ← username:password
       JWT:    Authorization: Bearer eyJhbGciOi...         ← token
       The am9objpqb2huMTIzNDU= text may look like a token, but it's just your username and password in Base64.

       Tokens are very common in stateless apps, which is why the two are often mentioned together. With JWT, it would work like this:
       1. POST /auth/login   username + password  → server returns a token
       2. GET  /auth/me      token                → 200
       3. GET  /profile      token                → 200
       You haven't built step 1, which creates the token, or the code that checks it. If you want tokens, adding JWT is the next step for project7.
     */
    /* Here's the full flow again for GET /auth/me with john / john12345.
       The header first
       Authorization: Basic am9objpqb2huMTIzNDU=
       Part	            Meaning
       Authorization	header that carries the proof of who you are
       Basic	        the type: username and password i.e. Basic Auth not JWT
       am9objpqb2huMTIzNDU=	Base64 of john:john12345
       The client joins them as john:john12345 and Base64 encodes that. It is not encryption, so use HTTPS.

       Request: GET /auth/me
         Authorization: Basic am9objpqb2huMTIzNDU=
           │
        1. BasicAuthenticationFilter
           reads the header, removes "Basic", decodes Base64
           → "john:john12345" → splits at ":" → "john", "john12345"
           │
        2. Creates an Authentication object (NOT verified yet)
           UsernamePasswordAuthenticationToken
             principal     = "john"        (String)
             credentials   = "john12345"   (raw password)
             authorities   = []            (empty)
             authenticated = false
           │
        3. AuthenticationManager (ProviderManager)
           picks a provider that can handle it
           │
        4. DaoAuthenticationProvider
           ├─ a. UserDetailsService.loadUserByUsername("john")
           │       → userRepository.findByUsername → your User + roles
           ├─ b. checks: locked? enabled? account expired?
           ├─ c. PasswordEncoder.matches("john12345", storedHash)
           └─ d. checks: password expired?
           │
        5. Creates a NEW Authentication object (verified)
             principal     = your User object
             credentials   = null          (raw password erased)
             authorities   = [ROLE_USER]
             authenticated = true
           │
        6. Stored in SecurityContext (held by SecurityContextHolder)
           │
        7. AuthorizationFilter
           is this user allowed to access /auth/me? → yes
           │
        8. Your me(Authentication authentication) method runs
           │
        9. Response sent → SecurityContext cleared
     */
    // http://localhost:8081/api/me  (Select basic auth in authentication tab and give username and password)
    @GetMapping("/me") // any logged-in user
    public String me(Authentication authentication) // Add the parameter authentication only if the method needs to know who is calling:
    {
        return "Logged in as " + authentication.getName() + " : " + authentication.getAuthorities();
    }

    // http://localhost:8081/api/admin/hello
    @GetMapping("/admin/hello") // ROLE_ADMIN only, Add the parameter authentication only if the method needs to know who is calling:
    public String admin()
    {
        return "Hello admin";
    }

    // http://localhost:8081/api/admin/adminWithInfo/hello
    @GetMapping("/admin/adminWithInfo/hello") // ROLE_ADMIN only, Add the parameter authentication only if the method needs to know who is calling:
    public String adminWithInfo(Authentication authentication)
    {
        return "Hello admin -> " + authentication.getName() + " " + authentication.getAuthorities();
    }

    /*
    It will fail only if the caller isn't an admin, which is what you want. An existing admin gets through.
    The security check does run first, before makeAdmin(). It checks the roles of the person calling, not the person named in the URL:
    PUT /api/admin/users/john/make-admin
                     ↑
                     the person being promoted (can be a normal user)
    Username and password sent with the request = the caller (must be an admin)
    Caller	                                Result
    Existing admin	                        200, John becomes an admin
    John or any normal user	                403 Forbidden
    No credentials or wrong password	    401 Unauthorized
     */
    // http://localhost:8081/api/admin/users/Suresh Bhat/make-admin
    @PutMapping("/admin/users/{username}/make-admin")
    public Map<String, String> makeAdmin(@PathVariable String username)
    {
        authService.makeAdmin(username);
        return Map.of("message", username + " is now an admin with ROLE_ADMIN authority.");
    }

    // http://localhost:8081/api/auth/password
    @PutMapping("/auth/password")
    public Map<String, String> changePassword(@Valid @RequestBody ChangePasswordRequest request, Authentication authentication)
    {
        authService.changePassword(authentication.getName(), request);
        return Map.of("message", "Password changed successfully");
    }

    /*
    STATELESS controls only the server, not your browser.
    1st time:  you type the password in the popup
               Server checks it → replies → forgets you
               Browser KEEPS the password

    Next time: Browser sends the password by itself
               Server checks it again, as if new → Hello admin
    So the server did ask for proof. Your browser answered silently, without showing you the popup.

    HTTP Basic has no real logout. The server remembers nothing, so only the client can forget your password.
    Where	            How to "log out"
    Incognito window	Close all Incognito windows
    Normal browser	    Quit the browser completely
    Postman	            Set Authorization to No Auth
    curl	            Leave out -u

    A /logout URL won't help here: the browser would keep the password and send it again.
    Tip: while testing, use an Incognito window, so closing it logs you out.
     */
}