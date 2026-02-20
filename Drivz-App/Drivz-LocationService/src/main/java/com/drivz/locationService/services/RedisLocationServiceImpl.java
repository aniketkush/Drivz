package com.drivz.locationService.services;

import com.drivz.locationService.dtos.DriverLocationDto;
import com.drivz.locationService.dtos.NearbyDriverRequestDto;
import com.drivz.locationService.dtos.SaveDriverLocationDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.GeoOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RedisLocationServiceImpl implements LocationService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // Redis key to store driver geo-locations
    private static final String DRIVER_GEO_OPS_KEY = "driver";

    // Radius (in kilometers) to search for nearby drivers
    private static final double SEARCH_RADIUS = 3.0;

    @Override
    public boolean saveDriverLocation(SaveDriverLocationDto dto) {
        try {
            // Get geo operations interface from Redis
            GeoOperations<String, String> geoOps = stringRedisTemplate.opsForGeo();

            // Save the driver's location (GeoLocation requires a name and a Point)
            geoOps.add(
                    DRIVER_GEO_OPS_KEY,
                    new RedisGeoCommands.GeoLocation<>(
                            dto.getDriverId(), // Name (used as key)
                            new Point(
                                    dto.getLongitude(),   // X (longitude)
                                    dto.getLatitude()   // Y (latitude)
                            )
                    )
            );

            // Print the GeoOperations object (for debugging/logging)
            System.out.println(geoOps.toString() + "  from location-service-implementation");

            return true;
        } catch (Exception e) {
            // Return false in case of any exception
            return false;
        }
    }

    @Override
    public List<DriverLocationDto> getNearByDriver(NearbyDriverRequestDto driverRequestDto) {
        // Get geo operations interface
        GeoOperations<String, String> geoOps = stringRedisTemplate.opsForGeo();

        // Define the search radius (in kilometers)
        Distance distance = new Distance(SEARCH_RADIUS, Metrics.KILOMETERS);

        // Create a circular area around the input coordinates to search within
        Circle within = new Circle(
                new Point(driverRequestDto.getLongitude(), driverRequestDto.getLatitude()), // Center point
                distance // Radius
        );

        // Fetch all drivers within the specified radius and include their coordinates in the response
        try {
            GeoResults<RedisGeoCommands.GeoLocation<String>> results = geoOps.radius(
                    DRIVER_GEO_OPS_KEY,
                    within,
                    RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs().includeCoordinates() // add this for fetch point from content
            );

            // Prepare a list to store the nearby drivers
            List<DriverLocationDto> drivers = new ArrayList<>();

            // Iterate over each GeoLocation result
            results.forEach(a -> drivers.add(
                    new DriverLocationDto().builder()
                            .driverId(a.getContent().getName())           // Get driver ID
                            .longitude(a.getContent().getPoint().getX())   // Get longitude (X)
                            .latitude(a.getContent().getPoint().getY())  // Get latitude (Y)
                            .build())
            );

            // Print the list of nearby drivers (for debugging/logging)
            drivers.forEach(System.out::println);

            // Return the final list of drivers
            return drivers;
        }
        catch (Exception e){
            System.out.println("something went wrong in finding drivers in redis");
            throw new RuntimeException();
            
        }
    }
}
