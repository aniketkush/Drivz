package com.drivz.commonLibrary.models;



import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Booking extends BaseModel {
    
    @Enumerated(value = EnumType.STRING)
    private BookingStatus bookingStatus;

    @Temporal(value = TemporalType.TIMESTAMP)
    private Date startTime;

    @Temporal(value = TemporalType.TIMESTAMP)
    private Date endTime;

    private Long totalDistance;
    
    private String otp;
    
//    private double totalCost;

    @ManyToOne(fetch = FetchType.LAZY)
    private Driver driver;

    @ManyToOne(fetch = FetchType.LAZY)
    private Passenger passenger;
    
    @OneToOne(cascade = CascadeType.ALL)
    private ExactLocation startLocation;
    
    @OneToOne(cascade = CascadeType.ALL)
    private ExactLocation endLocation;

//    @Enumerated(value = EnumType.STRING)
//    private PaymentMode paymentMode;
//    
    @OneToOne(mappedBy = "booking")
    private CancelRide cancelRide;

    @OneToOne(mappedBy = "booking")
    private Payment payment;
}