package com.drivz.authservice.services;

import com.drivz.authservice.dtos.PassengerDto;
import com.drivz.authservice.dtos.PassengerSingUpRequestDto;
import com.drivz.authservice.repository.PassengerRepository;
import com.drivz.commonLibrary.models.Passenger;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final PassengerRepository  passengerRepository;
    private final PasswordEncoder passwordEncoder;
    
    public AuthService(PassengerRepository passengerRepository, PasswordEncoder bCryptPasswordEncoder) {
        this.passengerRepository = passengerRepository;
        this.passwordEncoder = bCryptPasswordEncoder;
    }

 
    public PassengerDto signupPassenger(PassengerSingUpRequestDto passengerSingUpRequestDto){

        Passenger passenger = Passenger.builder()
                .email(passengerSingUpRequestDto.getEmail())
                .name(passengerSingUpRequestDto.getName())
                .password(passwordEncoder.encode(passengerSingUpRequestDto.getPassword()))
                .phoneNumber(passengerSingUpRequestDto.getPhoneNumber())
                .build();

        Passenger savedPassenger = passengerRepository.save(passenger);
        
        return PassengerDto.fromPassenger(savedPassenger);
    }
}
