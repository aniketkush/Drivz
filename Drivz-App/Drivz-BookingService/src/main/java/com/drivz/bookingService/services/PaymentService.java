package com.drivz.bookingService.services;

import com.drivz.bookingService.dtos.InitPaymentRequestDto;
import com.drivz.bookingService.dtos.PaymentResponseDto;
import com.drivz.bookingService.dtos.SelectPaymentModeRequestDto;
import com.drivz.commonLibrary.models.PaymentMode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public interface PaymentService {
    PaymentResponseDto initPayment(InitPaymentRequestDto requestDto);
    

    @Transactional
    PaymentResponseDto selectPaymentMode(
            Long bookingId, SelectPaymentModeRequestDto dto
    );
}
