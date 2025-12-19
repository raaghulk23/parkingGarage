package com.example.parkingGarage.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import com.example.parkingGarage.model.Car;
import com.example.parkingGarage.model.ParkingSession;
import com.example.parkingGarage.model.ParkingSpot;
import com.example.parkingGarage.model.User;
import com.example.parkingGarage.repository.ParkingSessionRepository;
import com.example.parkingGarage.repository.UserRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.example.parkingGarage.dto.ParkingSessionDTO;
import com.example.parkingGarage.repository.CarRepository;
import com.example.parkingGarage.repository.ParkingSpotRepository;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api/parking")
@RequiredArgsConstructor
public class ParkingSessionController {

    private final ParkingSpotRepository parkingSpotRepository;
    private final ParkingSessionRepository parkingSessionRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;

    @GetMapping("/active")
    public List<ParkingSession> getAllParkingSessions() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> existingUser = userRepository.findByEmail(email);
        Integer userId = existingUser.get().getId();
        return parkingSessionRepository.findActiveSessionByUserId(userId);
    }

    @PostMapping
    public ResponseEntity<?> addParkingSession(@Valid @RequestBody ParkingSessionDTO parkingSessionDTO) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> existingUser = userRepository.findByEmail(email);
        Integer userId = existingUser.get().getId();

        Optional<Car> existingCar = carRepository.findById(parkingSessionDTO.getCarId());
        if (existingCar.isEmpty() || !existingCar.get().getUserId().equals(userId)) {
            return ResponseEntity.status(Response.SC_BAD_REQUEST).build();
        }

        Optional<ParkingSpot> existingSpot = parkingSpotRepository.findBySpotNumberAndFloor(parkingSessionDTO.getSpotNumber(), parkingSessionDTO.getFloor());
        if (existingSpot.isEmpty() || existingSpot.get().isOccupied()) {
            return ResponseEntity.status(Response.SC_BAD_REQUEST).build();
        }

        ParkingSession savedSession = parkingSessionRepository.save(
            ParkingSession.builder()
                .parkingSpotId(existingSpot.get().getId())
                .userId(userId)
                .vehicleNumber(existingCar.get().getLicensePlate())
                .startTime(System.currentTimeMillis())
                .isActive(true)
                .carId(parkingSessionDTO.getCarId())
                .build()
        );

        existingSpot.get().setOccupied(true);
        parkingSpotRepository.save(existingSpot.get());

        // Build JSON response with car, session, and parking spot
        HashMap<String, Object> response = new HashMap<>();
        response.put("car", existingCar.get());
        response.put("session", savedSession);
        response.put("parkingSpot", existingSpot.get());

        return ResponseEntity.status(Response.SC_CREATED).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> endParkingSession(@PathVariable Integer id) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<User> existingUser = userRepository.findByEmail(email);
        Integer userId = existingUser.get().getId();

        Optional<ParkingSession> existingSession = parkingSessionRepository.findById(id);

        if(existingSession.isEmpty() || !existingSession.get().getUserId().equals(userId) || !existingSession.get().isActive()) {
            return ResponseEntity.status(Response.SC_BAD_REQUEST).build();
        }
        
        parkingSessionRepository.deleteById(id);

        ParkingSpot parkingSpot = parkingSpotRepository.findById(existingSession.get().getParkingSpotId()).get();
        parkingSpot.setOccupied(false);
        parkingSpotRepository.save(parkingSpot);

        return ResponseEntity.status(Response.SC_OK).build();          
    }    
}
