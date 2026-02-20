package com.drivz.bookingService.services;

import com.drivz.bookingService.dtos.*;
import org.springframework.stereotype.Service;

@Service
public interface BookingService {
    CreateBookingResponseDto createBooking(CreateBookingRequestDto createBookingDto);

    UpdateBookingResponseDto updateBooking(UpdateBookingRequestDto requestDto, long bookingId);

    boolean startRide(StartRideSocketRequestDto startRideSocketRequestDto);

    boolean checkAndMarkCabArrived(CabArrivedCheckDto cabArrivedCheckDto);
    
    RideCompletedResponseDto endRide(Long bookingId, EndRideRequestDto dto);

    RideCancelledResponse cancelRide(Long bookingId, CancelRideRequestDto dto);
}

