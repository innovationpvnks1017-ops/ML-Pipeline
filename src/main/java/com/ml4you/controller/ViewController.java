package com.ml4you.controller;

import com.ml4you.model.ModelTraining;
import com.ml4you.service.TrainingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class ViewController {

    private final TrainingService service;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("history", service.history());
        return "dashboard";
    }
}