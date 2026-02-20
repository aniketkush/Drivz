package com.drivz.locationService.controllers;

import com.drivz.locationService.dtos.DriverLocationDto;
import com.drivz.locationService.dtos.NearbyDriverRequestDto;
import com.drivz.locationService.dtos.SaveDriverLocationDto;
import com.drivz.locationService.services.LocationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/location")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/test")
    public ResponseEntity<?> testApi() {
        System.out.println("testing api called...");
        return new ResponseEntity<>(new String("this is from location service"), HttpStatus.OK);
    }

    @PostMapping("/drivers")
    public ResponseEntity<Boolean> saveDriverLocation(@RequestBody SaveDriverLocationDto saveDriverLocationDto) {
        try {
            boolean response = locationService.saveDriverLocation(saveDriverLocationDto);

            return response ? new ResponseEntity<>(response, HttpStatus.CREATED)
                    : new ResponseEntity<>(response, HttpStatus.NOT_ACCEPTABLE);
        } catch (Exception e) {
            return new ResponseEntity<>(false, HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    // this api called by booking-service for finding nearby drivers
    @PostMapping("/nearby/drivers")
    public ResponseEntity<List<DriverLocationDto>> getNearbyDrivers(@RequestBody NearbyDriverRequestDto nearbyDriverRequestDto) {
        try {
            List<DriverLocationDto> drivers = this.locationService.getNearByDriver(nearbyDriverRequestDto);
            return new ResponseEntity<>(drivers, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

//    @PostMapping("/check/arrived")
//    public ResponseEntity<Boolean> checkDriverArrived(@ResponseBody Exac)
}
