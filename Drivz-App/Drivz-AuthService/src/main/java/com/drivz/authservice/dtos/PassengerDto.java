package com.drivz.authservice.dtos;


import com.drivz.commonLibrary.models.Passenger;
import lombok.*;

import java.util.Date;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PassengerDto {

    private long id;
    private String name;
    private String email;
    private String password; // hashed password
    private String phoneNumber;
    private Date createdAt;
    
    
    public static PassengerDto fromPassenger(Passenger passenger){
        return PassengerDto.builder()
                .id(passenger.getId())
                .name(passenger.getName())
                .email(passenger.getEmail())
                .password(passenger.getPassword())
                .phoneNumber(passenger.getPhoneNumber())
                .createdAt(passenger.getCreatedAt())
                .build();
    }
}

