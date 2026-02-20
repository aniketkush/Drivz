package com.drivz.socketServer.controller;

import com.drivz.socketServer.api.PaymentApiClient;
import com.drivz.socketServer.dtos.PaymentResponseDto;
import com.drivz.socketServer.dtos.SelectPaymentModeRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/api/socket")
@RequiredArgsConstructor
public class PassengerRequestController {
    
    private final SimpMessagingTemplate simpMessagingTemplate;
    private final PaymentApiClient paymentApiClient;
    
    
    @MessageMapping("/payment/{bookingId}/select-mode")
    public void selectPaymentMode(@DestinationVariable Long bookingId, SelectPaymentModeRequestDto dto){
        PaymentResponseDto response = paymentApiClient.selectPaymentMode(bookingId,dto).getBody();

        // broadcast to passenger + driver
        simpMessagingTemplate.convertAndSend(
                "/topic/ride/" + bookingId + "/payment",
                response
        );
    }
}
