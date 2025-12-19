package com.example.parkingGarage.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarDTO {
    @Size(max = 7)
    private String licensePlate;
    private String make;
    private String color;   
    private Integer userId;
}
