package com.zerodha.zerodha_backend;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.zerodha.zerodha_backend.entity.User;
import com.zerodha.zerodha_backend.repository.UserRepository;

@RestController
@RequestMapping("/api/users")

@CrossOrigin(origins = {
    "http://10.32.71.5:5173",
    "https://zerodha-clone-tau-ten.vercel.app"
})

public class LoginController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginController(UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody User loginRequest) {

        Optional<User> userOptional =
                userRepository.findByEmail(loginRequest.getEmail());

        if (userOptional.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Invalid email or password!");
        }

        User user = userOptional.get();

        if (!passwordEncoder.matches(
                loginRequest.getPassword(), user.getPassword())) {

            return ResponseEntity.badRequest()
                    .body("Invalid email or password!");
        }

        return ResponseEntity.ok("Login successful!");
    }
}