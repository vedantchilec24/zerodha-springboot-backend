package com.zerodha.zerodha_backend.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.zerodha.zerodha_backend.entity.User;
import com.zerodha.zerodha_backend.repository.UserRepository;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://10.32.71.5:5173")
public class UserProfileController {

    @Autowired
    private UserRepository userRepository;

    // Get User Profile
    @GetMapping("/profile/{email}")
    public ResponseEntity<?> getUserProfile(@PathVariable String email) {

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        Map<String, Object> profile = new HashMap<>();

        profile.put("id", user.getId());
        profile.put("name", user.getName());
        profile.put("email", user.getEmail());
        profile.put("mobile", user.getMobile());

        return ResponseEntity.ok(profile);
    }

    // Update User Profile
    @PutMapping("/profile/{email}")
    public ResponseEntity<?> updateUserProfile(
            @PathVariable String email,
            @RequestBody Map<String, String> request) {

        User user = userRepository.findByEmail(email).orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        String name = request.get("name");
        String mobile = request.get("mobile");

        if (name == null || name.trim().isEmpty()
                || mobile == null || mobile.trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("Name and mobile are required");
        }

        user.setName(name.trim());
        user.setMobile(mobile.trim());

        userRepository.save(user);

        Map<String, Object> response = new HashMap<>();

        response.put("message", "Profile updated successfully!");
        response.put("id", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("mobile", user.getMobile());

        return ResponseEntity.ok(response);
    }
}