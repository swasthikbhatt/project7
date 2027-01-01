package com.example.project7.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

// Stateless: the server keeps no login session.
// A browser may still cache the Basic Auth password and resend it automatically.
// http://localhost:8081/login automatically spring use
// http://localhost:8081/logout u can use to log out manually
@RestController
@RequestMapping("web")
public class WebController
{
    /*
        You don't write /logout. Spring Security provides it, so you won't find it in any controller.
        It comes from this line in the second chain of SecurityConfig:
        .logout(Customizer.withDefaults());    // gives /logout
     */
    // http://localhost:8081/web/dashboard
    @GetMapping(value = "/dashboard", produces = "text/html;charset=UTF-8")
    public String dashboard(Authentication authentication)
    {
        String name = HtmlUtils.htmlEscape(authentication.getName());

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <title>Dashboard</title>
                    <style>
                        body   { font-family: Arial, sans-serif; background: #f1f5f9; }
                        .card  { max-width: 360px; margin: 80px auto; padding: 32px; background: white;
                                 border-radius: 12px; text-align: center;
                                 box-shadow: 0 4px 16px rgba(0,0,0,0.1); }
                        .btn   { display: inline-block; padding: 10px 28px; background: #dc2626;
                                 color: white; text-decoration: none; border-radius: 8px; font-weight: bold; }
                        .btn:hover { background: #b91c1c; }
                    </style>
                </head>
                <body>
                    <div class="card">
                        <h2>Welcome, %s</h2>
                        <p>You are logged in.</p>
                        <a class="btn" href="/logout">Logout</a>
                    </div>
                </body>
                </html>
                """.formatted(name);
    }
}