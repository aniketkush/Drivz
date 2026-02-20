package com.drivz.socketServer.helper;

import com.drivz.socketServer.dtos.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ApiCall {
    private final RestTemplate restTemplate;

    public ApiCall(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public boolean calledDriverLocationSaveApi(DriverLocationDto dto) {
        SaveDriverLocationDto locationApi = SaveDriverLocationDto.builder()
                .driverId(dto.getDriverId().toString())
                .longitude(dto.getLongitude())
                .latitude(dto.getLatitude())
                .build();
        ResponseEntity<Boolean> locationResponseEntity = restTemplate.postForEntity(
                "http://DRIVZ-LOCATIONSERVICE/api/location/driver",
                locationApi,
                Boolean.class
        );
        return Boolean.TRUE.equals(locationResponseEntity.getBody());
    }
    
    public ResponseEntity<UpdateBookingRequestDto> callBookingUpdateApi(UpdateBookingRequestDto requestDto, Long bookingId){
        return restTemplate
                .postForEntity("http://DRIVZ-BOOKINGSERVICE/api/booking/" + bookingId,
                        requestDto,
                        UpdateBookingRequestDto.class);
    }

    public boolean callBookingStartRide(StartRideSocketRequestDto dto) {
        return Boolean.TRUE.equals(restTemplate
                .postForEntity("http://DRIVZ-BOOKINGSERVICE/api/booking/start-ride/",
                        dto,
                        Boolean.class).getBody());
    }
}
