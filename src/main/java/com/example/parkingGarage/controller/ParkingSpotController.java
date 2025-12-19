package com.example.parkingGarage.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import java.util.List;
import com.example.parkingGarage.model.ParkingSpot;
import com.example.parkingGarage.repository.ParkingSpotRepository;

@RestController
@RequestMapping("/api/spot")
public class ParkingSpotController {
    
    private final ParkingSpotRepository parkingSpotRepository;  
    public ParkingSpotController(ParkingSpotRepository parkingSpotRepository) {
        this.parkingSpotRepository = parkingSpotRepository;
    }

    @GetMapping
    public List<ParkingSpot> getAllParkingSpots() {
        return parkingSpotRepository.findAll();
    }

    @GetMapping("/available")
    public List<ParkingSpot> getAvailableParkingSpots() {
        return parkingSpotRepository.findByIsOccupied(false);
    }

    @PostMapping
    public ResponseEntity<ParkingSpot> addParkingSpot(ParkingSpot parkingSpot) {
        ParkingSpot savedSpot = parkingSpotRepository.save(parkingSpot);
        return ResponseEntity.status(Response.SC_CREATED).body(savedSpot);   
    }

    /*@PostMapping
    public ResponseEntity<ParkingSpot> updateSpot(ParkingSpot parkingSpot) {
        ParkingSpot savedSpot = parkingSpotRepository.save(parkingSpot);
        return ResponseEntity.status(Response.SC_CREATED).body(savedSpot);   
    }*/


}
