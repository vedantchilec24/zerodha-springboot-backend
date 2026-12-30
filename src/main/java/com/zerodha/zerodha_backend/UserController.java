
package com.zerodha.zerodha_backend;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.zerodha.zerodha_backend.entity.User;
import com.zerodha.zerodha_backend.repository.UserRepository;

@RestController
@RequestMapping("/api/users")

@CrossOrigin(origins = {
    "http://10.32.71.5:5173",
    "https://zerodha-clone-tau-ten.vercel.app"
})

public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest()
                    .body("Email already registered!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);

        return ResponseEntity.ok(
                "User registered successfully! ID: " + savedUser.getId()
        );
    }
}
