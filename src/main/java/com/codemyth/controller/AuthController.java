package com.codemyth.controller;

import com.codemyth.entity.User;
import com.codemyth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Controller
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthController(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/auth")
    public String showAuthPage(Model model,
                               @RequestParam(value = "error", required = false) String error,
                               @RequestParam(value = "logout", required = false) String logout,
                               @RequestParam(value = "registerSuccess", required = false) String registerSuccess,
                               @RequestParam(value = "registerError", required = false) String registerError,
                               @RequestParam(value = "username", required = false) String username) {

        User user = new User();
        if (username != null) {
            user.setUsername(username);
        }

        model.addAttribute("user", user);

        if (error != null) {
            model.addAttribute("loginError", true);
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", true);
        }
        if (registerSuccess != null) {
            model.addAttribute("registerSuccess", "Registration successful! Please login.");
        }
        if (registerError != null) {
            model.addAttribute("registerError", registerError);
        }

        return "auth";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user) {
        String trimmedUsername = user.getUsername().trim();
        String trimmedEmail = user.getEmail().trim();

        // Check if username already exists
        if (userRepo.findByUsername(trimmedUsername).isPresent()) {
            String errorMessage = UriUtils.encode("Username already exists!", StandardCharsets.UTF_8);
            return "redirect:/auth?registerError=" + errorMessage + "&username=" + trimmedUsername;
        }

        // Check if email already exists
        if (userRepo.findByEmail(trimmedEmail).isPresent()) {
            String errorMessage = UriUtils.encode("Email already registered!", StandardCharsets.UTF_8);
            return "redirect:/auth?registerError=" + errorMessage + "&username=" + trimmedUsername;
        }

        // Encode password and save user
        user.setUsername(trimmedUsername);
        user.setEmail(trimmedEmail);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Set default role
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("USER");
        }

        userRepo.save(user);
        return "redirect:/auth?registerSuccess=true";
    }
}
