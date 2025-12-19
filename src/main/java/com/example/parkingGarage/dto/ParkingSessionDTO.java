package com.example.parkingGarage.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ParkingSessionDTO {
    private String spotNumber;
    private Integer floor;
    private Integer carId;
}
