package com.example.parkingGarage.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

import com.example.parkingGarage.model.ParkingSpot;
import org.springframework.data.repository.query.Param;

public interface ParkingSpotRepository extends JpaRepository<ParkingSpot, Integer> {
    List <ParkingSpot> findByIsOccupied(boolean isOccupied);
    @Query("SELECT ps FROM ParkingSpot ps WHERE ps.spotNumber = :spotNumber and ps.floor = :floorNumber")
    Optional<ParkingSpot> findBySpotNumberAndFloor(@Param("spotNumber") String spotNumber, @Param("floorNumber") int floorNumber);
}
