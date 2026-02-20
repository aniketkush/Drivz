package com.drivz.socketServer.dtos;

import com.drivz.commonLibrary.models.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CancelRideRequestDto {
    
    private Long userId;
    private Role role;
    
    private String reason;
}
