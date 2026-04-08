package com.ml4you.controller;

import com.ml4you.service.TrainingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class ViewController {

    private final TrainingService service;

    // The logic: Let the browser decide based on localStorage
    // If we want a hard redirect from the server, we would need Spring Security.
    // For now, this serves the dashboard, and the dashboard checks for a user.

    @GetMapping("/")
    public String home() {
        return "dashboard";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth";
    }

    @GetMapping("/admin")
    public String adminPage() {
        return "admin";
    }
}