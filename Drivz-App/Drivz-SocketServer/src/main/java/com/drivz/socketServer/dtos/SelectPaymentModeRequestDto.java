package com.drivz.socketServer.dtos;

import com.drivz.commonLibrary.models.PaymentMode;
import lombok.Data;

@Data
public class SelectPaymentModeRequestDto {
    private PaymentMode paymentMode;
    private long passengerId;
}
