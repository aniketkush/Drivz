package com.drivz.socketServer.dtos;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CabArrivedCheckDto {
    private Long bookingId;
    private Long driverId;

    private double driverLat;
    private double driverLng;

}
