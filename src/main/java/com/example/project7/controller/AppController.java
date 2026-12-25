package com.example.project7.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("app")
public class AppController
{
    @GetMapping("/home")
    public String home()
    {
        return  "Welcome";
    }
}