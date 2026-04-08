package com.ml4you.controller;

import com.ml4you.model.ModelTraining;
import com.ml4you.model.User;
import com.ml4you.respository.ModelTrainingRepository; // Ensure spelling matches your project
import com.ml4you.respository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor // This handles the injection for "final" fields
@CrossOrigin("*")
public class AdminController {

    // These MUST be final so @RequiredArgsConstructor can inject them
    private final UserRepository userRepo;
    private final ModelTrainingRepository repo;

    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    @PutMapping("/role/{id}")
    public User changeRole(@PathVariable Long id, @RequestParam String role) {
        User user = userRepo.findById(id).orElseThrow();
        user.setRole(role);
        return userRepo.save(user);
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        // Now 'repo' won't be null
        List<User> users = userRepo.findAll();
        List<ModelTraining> trainings = repo.findAll();

        // Grouping logic for Pie Chart
        Map<String, Long> datasetCounts = trainings.stream()
                .collect(Collectors.groupingBy(ModelTraining::getDatasetName, Collectors.counting()));

        // Grouping logic for Bar Chart
        Map<String, Long> algoCounts = trainings.stream()
                .collect(Collectors.groupingBy(ModelTraining::getAlgorithm, Collectors.counting()));

        return Map.of(
                "totalUsers", users.size(),
                "totalTrainings", trainings.size(),
                "datasets", datasetCounts,
                "algorithms", algoCounts
        );
    }
}