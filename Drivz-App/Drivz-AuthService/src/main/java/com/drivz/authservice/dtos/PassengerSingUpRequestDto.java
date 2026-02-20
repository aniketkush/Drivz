package com.drivz.authservice.dtos;

import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PassengerSingUpRequestDto {

    private String name;
    private String email;
    private String password; // hashed password
    private String phoneNumber;
}
