package com.drivz.bookingService.services;

import com.drivz.bookingService.dtos.InitPaymentRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentAsyncService {
    private final PaymentService paymentService;
    
    @Async
    public void initPaymentAsync(InitPaymentRequestDto dto){
        paymentService.initPayment(dto);
    }
}
