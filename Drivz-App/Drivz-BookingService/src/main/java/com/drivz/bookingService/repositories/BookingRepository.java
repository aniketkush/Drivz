package com.drivz.bookingService.repositories;

import com.drivz.commonLibrary.models.Booking;
import com.drivz.commonLibrary.models.BookingStatus;
import com.drivz.commonLibrary.models.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Modifying
    @Transactional
    @Query("""
                UPDATE Booking b
                SET b.bookingStatus = :status,
                    b.driver = :driverId,
                    b.otp = :otp
                WHERE b.id = :id
            """)
    void updateBookingById(@Param("id") Long id, @Param("status") BookingStatus status, @Param("driverId") Driver driverId, @Param("otp") String otp);
}
