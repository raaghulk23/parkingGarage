package com.example.parkingGarage.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.data.repository.query.Param;

import com.example.parkingGarage.model.ParkingSession;  

public interface ParkingSessionRepository extends JpaRepository<ParkingSession, Integer> { 
    @Query("SELECT p FROM ParkingSession p WHERE p.userId = :userId and p.isActive = true")
    List<ParkingSession> findActiveSessionByUserId(@Param("userId") Integer userId);
}
