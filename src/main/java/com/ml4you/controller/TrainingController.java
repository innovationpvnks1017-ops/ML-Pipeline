package com.ml4you.controller;

import com.ml4you.model.ModelTraining;
import com.ml4you.service.TrainingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TrainingController {

    private final TrainingService service;

    @PostMapping("/analyze")
    public List<Map<String, String>> analyze(@RequestBody Map<String, String> request) {
        return service.analyzeCsv(request.get("base64"));
    }

    @PostMapping("/train")
    public ModelTraining train(@RequestBody Map<String, Object> requestMap) {
        return service.train(requestMap);
    }

    @GetMapping("/history")
    public List<ModelTraining> history() {
        return service.history();
    }
}