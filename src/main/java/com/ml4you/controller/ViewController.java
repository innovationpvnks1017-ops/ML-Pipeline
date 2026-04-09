package com.ml4you.controller;

import com.ml4you.service.TrainingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class ViewController {

    @GetMapping("/")
    public String landingPage() {
        return "index"; // The new landing page
    }

    @GetMapping("/dashboard")
    public String dashboardPage() {
        return "dashboard"; // Your existing pipeline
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