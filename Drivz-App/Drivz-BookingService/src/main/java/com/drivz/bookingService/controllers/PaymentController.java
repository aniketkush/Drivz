package com.drivz.bookingService.controllers;

import com.drivz.bookingService.dtos.InitPaymentRequestDto;
import com.drivz.bookingService.dtos.PaymentResponseDto;
import com.drivz.bookingService.services.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/init")
    public ResponseEntity<PaymentResponseDto> initPayment(@RequestBody InitPaymentRequestDto requestDto){
        
       PaymentResponseDto paymentDto =  paymentService.initPayment(requestDto);
        
        return ResponseEntity.ok(paymentDto);
    }
}
