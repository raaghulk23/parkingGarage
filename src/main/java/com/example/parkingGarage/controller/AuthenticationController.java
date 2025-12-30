package com.example.parkingGarage.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.parkingGarage.dto.UserDTO;
import com.example.parkingGarage.dto.UserLoginDTO;
import com.example.parkingGarage.model.User;
import com.example.parkingGarage.repository.UserRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.RequestBody;
import com.example.parkingGarage.utils.JwtUtil;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserDTO dto) {
        Optional<User> existingUser = userRepository.findByEmail(dto.getEmail());
        if (existingUser.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User Already Registered");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }
        String password = passwordEncoder.encode(dto.getPassword());
        User u = User.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .password(password) // In a real application, hash the password
                .build();
        userRepository.save(u);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "User created successfully");
        response.put("user", u);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PostMapping(path = "/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody UserLoginDTO userLoginDTO){
        Optional<User> existingUser = userRepository.findByEmail(userLoginDTO.getEmail());
        if (existingUser.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User Not Registered");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        User u = existingUser.get();
        if(passwordEncoder.matches(userLoginDTO.getPassword(), u.getPassword())) {
            String token = jwtUtil.generateToken(u.getEmail());
            return new ResponseEntity<>(Map.of("token", token), HttpStatus.OK);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Invalid Credentials"); 
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUserDetails() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User Not Found");  
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        User u = existingUser.get();
        UserDTO userDTO = UserDTO.builder()
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .email(u.getEmail())
                .build();
        return new ResponseEntity<>(userDTO, HttpStatus.OK);
    }   

}
