package com.drivz.socketServer.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StartRideSocketRequestDto {
    private Long bookingId;
    private Long driverId;
    private String otp;
}
