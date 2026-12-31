package com.example.project7.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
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
    /*@Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }*/

    // This use both salt and pepper.
    // We can use BCryptPasswordEncoder also, but Pbkdf2PasswordEncoder add extra layer of defence by adding pepper.
    @Bean
    public PasswordEncoder passwordEncoder(@Value("${app.pepper}") String pepper)
    {
        return new Pbkdf2PasswordEncoder(
                pepper,   // secret pepper from the server
                16,       // salt length in bytes (salt is generated for you)
                600_000,  // iterations
                Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256);
    }

    /*
    If you leave the line out, the default is IF_REQUIRED, not STATELESS. So the full stateless setting does not switch on by itself.
    In your project, though, you'd see almost the same behaviour. In Spring Security 6 and later, Basic Auth doesn't save your login in the session by default, so you still have to send the username and password with every request.

                                            Without the line	                    With STATELESS
    Policy	                                IF_REQUIRED	                            STATELESS
    Basic Auth login remembered?	        No	                                    No
    Can Spring Security create a session?	Yes, if some feature needs one	        No
    Is an existing session login used?	    Yes	                                    No
     */
    /*
        1. Register (once)
        You send a username and password to POST /api/auth/register. The app hashes the password and saves the user with ROLE_USER. No login is needed.

        2. Call a protected URL
        You open GET /api/auth/me. The server asks, "Who are you?" The browser shows a popup, and you type your username and password.

        3. The server checks
        It finds the user, compares the password with the stored hash and checks the role. Then it replies and forgets you. That's stateless.

        4. Call again
        The server has forgotten you, so it needs the password again. You don't see a popup because the browser remembered it and sends it for you.
        Server:   remembers nothing
        Browser:  remembers your password and sends it every time

        5. Where CSRF comes in
        While the browser still remembers your password, you visit a bad website. That site tells your browser:
        "Send a request to localhost:8081."
        The browser may attach your password to it. The server sees a correct password and thinks you asked for it. That trick is CSRF.
        It's like a helper who carries your ID card and shows it whenever he goes to the office. A stranger can't read the card, but can trick the helper into going there.

        6. What this means for you now
        You're learning on your own machine, using the browser only to read data and Postman for the rest. So keep csrf.disable() and carry on. You don't need to change anything.

        Word	        Simple meaning
        Stateless	    Server forgets you after each request
        Basic Auth	    Username and password sent with every request
        CSRF	        Another site makes your browser send a request as you

        Turn CSRF protection on when a browser sends the login automatically and your app changes data.
        Your app	                                                                    CSRF protection
        Web pages with form login (session cookie)	                                    On
        React or Angular front end using a cookie to log in (even if it holds a JWT)	On
        Users log in through the browser's Basic Auth popup and can change data	        On
        API used only by Postman, curl, a mobile app or another backend	                Off
        Front end sending a JWT in the Authorization header	Usually                     Off

        Ask yourself one question: "Will the browser attach the login by itself?" If yes, turn it on. If no, you can leave it off.
        For your project now: keep it off.
        Turning it on isn't just deleting csrf.disable(). Your POST and PUT requests would be rejected until the client also sends a CSRF token, and a stateless app needs extra setup to issue that token, usually in a cookie. Do that when you build a browser front end that needs it.
     */
    /*
        Client -> Tomcat -> Security Filter1 -> Security Filter2 -> Security Filter3 -> Dispactcher Servelt -> Controller
        Client -> Tomcat -> Filter Chain -> Dispactcher Servelt -> Controller

        Mainly there are 4 kind/types of filters:
        Exploit Protection Filter (For CSRF attacks, etc)
        Authentication Filters
        Exception Handling Boundary Filters
        Authorization Filters

        But Tomcat knows only DelegatingFilterProxy(This is also a Filter)
        This is like a if else ladder first it will go to first SecurityFilterChain then second then last like that.

        Tomcat -> DelegatingFilterProxy
                        -> SecurityFilterChain /api/**
                        -> SecurityFilterChain /admin/**
                        -> SecurityFilterChain /*
     */
    @Bean
    @Order(1) // Postman: /api/**
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception
    {
        http
                .securityMatcher("/api/**")           // only URLs starting with /api/
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // It tells Spring Security: "Never remember a logged-in user between requests." Means in instagram for every like or comment we have to attch the username and password.
                .csrf(csrf -> csrf.disable()) // only for testing with Postman/curl
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/register", "/error").permitAll() // Permit both URL /api/auth/register and /error, No authentication needed for this, Both URLs can be accessed without logging in.
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    @Order(2) // Form Login for all other URLs i.e Browser: everything else
    public SecurityFilterChain webChain(HttpSecurity http) throws Exception
    {
        /*
        It means anyone can access /error without logging in.
        /error is Spring Boot's built-in URL for showing error responses. You don't write it. When something fails, the request is passed to it internally:

        POST /api/auth/register  (username already taken)
           → your service throws 409
           → Spring Boot forwards to /error
           → /error builds the JSON response

        Without permitAll(), /error itself would require login. For someone not logged in, such as a new user registering, the real error gets hidden:

	    What the client sees
        With permitAll()	409 "Username already taken" (with include-message=always)
        Without it	401, or a redirect to the login page
         */
        http
                // .securityMatcher("/web/**")           // only URLs starting with /web/, Remove the securityMatcher line. With it, this chain handles only /web/**, but the login and logout pages are at /login and /logout. No chain would handle them, so you'd get 404 again.
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .formLogin(Customizer.withDefaults())  // gives /login
                .logout(Customizer.withDefaults());    // gives /logout
        return http.build();
    }
}