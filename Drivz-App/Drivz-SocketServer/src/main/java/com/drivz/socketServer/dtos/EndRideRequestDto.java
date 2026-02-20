package com.drivz.socketServer.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EndRideRequestDto {
    private Long driverId;
    private Double lat;
    private Double lng;
}
