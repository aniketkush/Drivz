package com.drivz.socketServer.dtos;

import com.drivz.commonLibrary.models.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RideStatusUpdateDto {
    
    private Long bookingId;
    
    private BookingStatus status;
}
