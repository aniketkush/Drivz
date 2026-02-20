package com.drivz.socketServer.api;

import com.drivz.socketServer.dtos.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
@Service
@FeignClient(
        name = "drivz-bookingService",
        path = "/api/booking"
)

public interface BookingServiceApi {
    @PostMapping("/internal/cab-arrived")
    ResponseEntity<Boolean> checkCabArrived(@RequestBody CabArrivedCheckDto dto);

    @PostMapping("/{bookingId}/end-ride")
    RideCompletedResponseDto endRide(@PathVariable Long bookingId, @RequestBody EndRideRequestDto endRideRequest);

    @PostMapping("/{bookingId}/cancel")
    RideCancelledResponse cancelRide(@PathVariable Long bookingId, @RequestBody CancelRideRequestDto cancelDto);
}
