package com.drivz.socketServer.api;

import com.drivz.socketServer.dtos.PaymentResponseDto;
import com.drivz.socketServer.dtos.SelectPaymentModeRequestDto;
import jakarta.ws.rs.Path;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "drivz-bookingService",
        path = "/api/payment"
)
public interface PaymentApiClient {
    
    @PostMapping("/{bookingId}/select-mode")
    ResponseEntity<PaymentResponseDto> selectPaymentMode(@PathVariable Long bookingId, @RequestBody SelectPaymentModeRequestDto dto);
}
