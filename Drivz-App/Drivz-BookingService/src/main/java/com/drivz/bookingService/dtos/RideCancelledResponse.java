package com.drivz.bookingService.dtos;

import com.drivz.commonLibrary.models.BookingStatus;
import com.drivz.commonLibrary.models.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideCancelledResponse {
    private Long bookingId;
    private BookingStatus status;
    private Role cancelledBy;
    private String reason;
    
}
