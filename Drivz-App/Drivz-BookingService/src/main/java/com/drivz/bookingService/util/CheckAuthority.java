package com.drivz.bookingService.util;

import com.drivz.bookingService.dtos.CancelRideRequestDto;
import com.drivz.commonLibrary.models.Booking;
import com.drivz.commonLibrary.models.Role;

public class CheckAuthority {
    public static void validateCancellationAuthority(Booking booking, CancelRideRequestDto req) {
        if (req.getRole() == Role.PASSENGER &&
                !booking.getPassenger().getId().equals(req.getUserId())) {
            throw new SecurityException("Passenger mismatch");
        }

        if (req.getRole() == Role.DRIVER &&
                !booking.getDriver().getId().equals(req.getUserId())) {
            throw new SecurityException("Driver mismatch");
        }
    }

   
}
