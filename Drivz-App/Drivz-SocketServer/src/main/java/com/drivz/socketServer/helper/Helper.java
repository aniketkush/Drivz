package com.drivz.socketServer.helper;

import com.drivz.socketServer.api.BookingServiceApi;
import com.drivz.socketServer.dtos.CabArrivedCheckDto;
import com.drivz.socketServer.dtos.DriverLocationDto;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class Helper {
    private final Map<Long, Long> lastPersistedMap = new ConcurrentHashMap<>();
    private final ApiCall apiCall;
    private final BookingServiceApi bookingServiceApi;
    
    
    public Helper(ApiCall apiCall, BookingServiceApi bookingServiceApi) {
        this.apiCall = apiCall;
        this.bookingServiceApi = bookingServiceApi;
    }

    public boolean shouldPersist(Long bookingId) {
        long now = System.currentTimeMillis();
        long lastSaved = lastPersistedMap.getOrDefault(bookingId,0L);
        
        if(now - lastSaved >= 30_000){
            lastPersistedMap.put(bookingId,now);
            return true;
        }
        return false;
    }

    public boolean persistDriverLocation(DriverLocationDto driverLocationDto) {
       return apiCall.calledDriverLocationSaveApi(driverLocationDto);
    }


    public String generateOtp() {
        SecureRandom random = new SecureRandom();
        int otp = 1000 + random.nextInt(9000);
        return String.valueOf(otp);
    }

    public boolean checkCabArrived(DriverLocationDto driverLocationDto) {
        
        CabArrivedCheckDto request = new CabArrivedCheckDto().builder()
                .bookingId(driverLocationDto.getBookingId())
                .driverId(driverLocationDto.getDriverId())
                .driverLat(driverLocationDto.getLatitude())
                .driverLng(driverLocationDto.getLongitude())
                .build();
        
        return bookingServiceApi.checkCabArrived(request).getBody();
        
    }
}
