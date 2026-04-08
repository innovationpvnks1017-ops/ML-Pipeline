package com.ml4you.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    @Email(message = "Invalid email format")
    @Pattern(regexp = ".*@gmail\\.com$", message = "Only @gmail.com addresses are allowed")
    private String email;

    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    private String role;     // "USER" or "ADMIN"
}