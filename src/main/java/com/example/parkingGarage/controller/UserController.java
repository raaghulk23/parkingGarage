package com.example.parkingGarage.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.example.parkingGarage.repository.UserRepository;
import com.example.parkingGarage.model.User;
import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<User> addUser(User user) {
        User savedUser = userRepository.save(user);
        return ResponseEntity.status(Response.SC_CREATED).body(savedUser);   
    }
}
