package com.example.parkingGarage.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.parkingGarage.model.Car;
import java.util.List;

public interface CarRepository extends JpaRepository<Car, Integer> {
    List<Car> findByUserId(Integer userId);
}
