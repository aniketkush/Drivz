package com.drivz.bookingService.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InitPaymentRequestDto {
    
    private Long bookingId;
    private Double amount;
}
