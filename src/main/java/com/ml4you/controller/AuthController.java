package com.ml4you.controller;

import com.ml4you.model.User;
import com.ml4you.respository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin("*")
public class AuthController {

    @Autowired private UserRepository userRepo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {
        // 1. Email Domain Check
        if (!user.getEmail().endsWith("@gmail.com")) {
            return ResponseEntity.badRequest().body("Error: Only @gmail.com emails are allowed.");
        }

        // 2. Length Check
        if (user.getPassword().length() < 6) {
            return ResponseEntity.badRequest().body("Error: Password must be at least 6 characters.");
        }

        // 3. Password Strength Check
        String strength = checkPasswordStrength(user.getPassword());
        if (strength.equals("Weak")) {
            return ResponseEntity.badRequest().body("Error: Password is too weak. Add numbers/special characters.");
        }

        if (userRepo.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body("Error: Email is already taken!");
        }

        // 4. Encryption
        user.setPassword(encoder.encode(user.getPassword()));
        user.setRole("USER");

        User savedUser = userRepo.save(user);
        return ResponseEntity.ok(Map.of("message", "User registered successfully!", "strength", strength));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        User user = userRepo.findByEmail(body.get("email"));

        // Use encoder.matches to compare raw password with the encrypted hash
        if (user != null && encoder.matches(body.get("password"), user.getPassword())) {
            return ResponseEntity.ok(user);
        }
        return ResponseEntity.status(401).body("Invalid email or password");
    }

    private String checkPasswordStrength(String pass) {
        boolean hasNum = pass.matches(".*\\d.*");
        boolean hasUpper = pass.matches(".*[A-Z].*");
        boolean hasSpecial = pass.matches(".*[!@#$%^&*].*");

        if (pass.length() >= 10 && hasNum && hasUpper && hasSpecial) return "Strong";
        if (pass.length() >= 8 && (hasNum || hasSpecial)) return "Medium";
        if (pass.length() >= 6) return "Weak"; // You can block registration here if it's weak
        return "Invalid";
    }
}