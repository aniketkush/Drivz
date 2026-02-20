package com.drivz.ReviewService.entities;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"HibernateLazyInitializer","handler","bookings"})
public class Passenger extends BaseModel {
    private String name;

    @OneToMany(mappedBy = "passenger")
    private final List<Booking> bookings = new ArrayList<>();
}