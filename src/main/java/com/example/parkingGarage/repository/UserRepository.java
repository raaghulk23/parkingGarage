package com.example.parkingGarage.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.parkingGarage.model.User;

public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);    
}
