package com.drivz.ReviewService.repositories;

import com.drivz.ReviewService.entities.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking,Long> {
    
//    @Query("select r from Booking b inner join Review r on b.id = r.bookingId where b.id = :bookingId")
//    Review findReviewByBookingId(Long bookingId);
}
