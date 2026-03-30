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
@CrossOrigin
public class TrainingController {

    private final TrainingService service;

    @PostMapping("/train")
    public ModelTraining train(@RequestBody Map<String, Object> requestMap) {

        ModelTraining request = new ModelTraining();

        request.setDatasetName((String) requestMap.get("datasetName"));
        request.setAlgorithm((String) requestMap.get("algorithm"));

        // 🔥 CUSTOM DATASET (BASE64)
        request.setCustomDataset((String) requestMap.get("customDataset"));

        return service.train(request);
    }

    @GetMapping("/history")
    public List<ModelTraining> history() {
        return service.history();
    }
}