package com.drivz.bookingService.util;

import com.drivz.commonLibrary.models.Booking;

import java.util.Random;

public class MockFare {
    
    // Todo: make it realistic
    public static double calculateFare(Booking booking){
        return 200 + new Random().nextInt(100);
    }
}
