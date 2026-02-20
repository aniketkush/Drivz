package com.drivz.locationService.services;

import com.drivz.locationService.dtos.DriverLocationDto;
import com.drivz.locationService.dtos.NearbyDriverRequestDto;
import com.drivz.locationService.dtos.SaveDriverLocationDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface LocationService {

    boolean saveDriverLocation(SaveDriverLocationDto dto);
    
    List<DriverLocationDto> getNearByDriver(NearbyDriverRequestDto driverRequestDto);

}
