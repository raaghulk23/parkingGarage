package com.example.parkingGarage.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.parkingGarage.model.Car;
import com.example.parkingGarage.model.User;
import com.example.parkingGarage.repository.CarRepository;
import com.example.parkingGarage.repository.UserRepository;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import lombok.RequiredArgsConstructor;
 
@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
public class CarController {    
    
    private final CarRepository carRepository;
    private final UserRepository userRepository;

    @GetMapping
    public List<Car> getAllCars() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> existingUser = userRepository.findByEmail(email);
        return carRepository.findByUserId(existingUser.get().getId());
    }

    @PostMapping
    public ResponseEntity<Car> addCar(@Valid @RequestBody Car car) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> existingUser = userRepository.findByEmail(email);
        Car c = Car.builder()
                .licensePlate(car.getLicensePlate())
                .make(car.getMake())
                .color(car.getColor())
                .userId(existingUser.get().getId())
                .build();
        Car savedCar = carRepository.save(c);
        return ResponseEntity.ok(savedCar);
    }

    @DeleteMapping("/{carId}")
    public ResponseEntity<Map<String, Object>> deleteCar(@PathVariable Integer carId) {
        System.out.println("Deleting car with ID: " + carId);
        carRepository.deleteById(carId);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Car deleted successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
