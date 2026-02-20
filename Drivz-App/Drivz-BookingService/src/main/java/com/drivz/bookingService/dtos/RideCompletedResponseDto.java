package com.drivz.bookingService.dtos;

import com.drivz.bookingService.util.MockFare;
import com.drivz.commonLibrary.models.Booking;
import com.drivz.commonLibrary.models.BookingStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RideCompletedResponseDto {
    private Long bookingId;
    private BookingStatus status;
    private double fare;

    public static RideCompletedResponseDto from(Booking booking) {
        return RideCompletedResponseDto.builder()
                .bookingId(booking.getId())
                .status(booking.getBookingStatus())
                .fare(MockFare.calculateFare(booking))
                .build();
    }
}

