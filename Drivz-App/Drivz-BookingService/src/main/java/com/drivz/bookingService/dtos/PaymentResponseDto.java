package com.drivz.bookingService.dtos;

import com.drivz.commonLibrary.models.PaymentMode;
import com.drivz.commonLibrary.models.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponseDto {
    private Long bookingId;
    private Double amount;
    private PaymentMode mode;
    private PaymentStatus status;
}
