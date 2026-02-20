package com.drivz.socketServer.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DriverLocationDto {

    private Long bookingId;
    private Long driverId;

    private Double longitude;
    private Double latitude;

    private Long timeStamp;
}
