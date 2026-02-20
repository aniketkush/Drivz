package com.drivz.bookingService.util;

public class GeoUtil {

    // Radius of the Earth in meters (mean radius)
    private static final double EARTH_RADIUS_METERS = 6371000;

    /**
     * Calculates the distance between two geographic points
     * (driver and passenger) using latitude and longitude.
     *
     * @param driverLat     Driver latitude in degrees
     * @param driverLng     Driver longitude in degrees
     * @param passengerLat  Passenger latitude in degrees
     * @param passengerLng  Passenger longitude in degrees
     * @return distance between the two points in meters
     */
    public static double distanceInMeters(
            double driverLat, double driverLng,
            double passengerLat, double passengerLng) {

        // Difference in latitude between passenger and driver (converted to radians)
        double dLat = Math.toRadians(passengerLat - driverLat);

        // Difference in longitude between passenger and driver (converted to radians)
        double dLng = Math.toRadians(passengerLng - driverLng);

        // Convert driver latitude from degrees to radians
        double rDriverLat = Math.toRadians(driverLat);

        // Convert passenger latitude from degrees to radians
        double rPassengerLat = Math.toRadians(passengerLat);

        // Haversine formula:
        // a = sin²(Δlat / 2) +
        //     cos(lat1) * cos(lat2) * sin²(Δlon / 2)
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(rDriverLat) * Math.cos(rPassengerLat)
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        // c = 2 * atan2( √a, √(1 − a) )
        // This gives the angular distance in radians
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        // Distance = Earth radius × angular distance
        return EARTH_RADIUS_METERS * c;
    }
}
